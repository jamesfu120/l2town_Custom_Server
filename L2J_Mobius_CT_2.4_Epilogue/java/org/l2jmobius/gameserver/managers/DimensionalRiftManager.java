/*
 * This file is part of the L2J Mobius project.
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.l2jmobius.gameserver.managers;

import java.io.File;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.config.GeneralConfig;
import org.l2jmobius.gameserver.config.ServerConfig;
import org.l2jmobius.gameserver.data.SpawnTable;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.item.enums.ItemProcessType;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.entity.spawns.Spawn;
import org.l2jmobius.gameserver.mechanics.sevensigns.DimensionalRift;
import org.l2jmobius.gameserver.mechanics.sevensigns.DimensionalRiftRoom;
import org.l2jmobius.gameserver.network.serverpackets.NpcHtmlMessage;

/**
 * Manages the logic and lifecycle of {@code DimensionalRift} instances.<br>
 * This class handles the creation, tracking, and management of rift rooms within the game world.
 * @author kombat
 */
public class DimensionalRiftManager
{
	private static final Logger LOGGER = Logger.getLogger(DimensionalRiftManager.class.getName());
	private final Map<Byte, Map<Byte, DimensionalRiftRoom>> _rooms = new HashMap<>(7);
	private static final int DIMENSIONAL_FRAGMENT_ITEM_ID = 7079;
	
	/**
	 * Retrieves the singleton instance of the {@code DimensionalRiftManager}.<br>
	 * This provides a global access point to manage dimensional rift mechanics.
	 * @return The active {@code DimensionalRiftManager} instance.
	 */
	public static DimensionalRiftManager getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	/**
	 * Initializes the {@code DimensionalRiftManager}.<br>
	 * This constructor loads all rooms and spawns.
	 */
	protected DimensionalRiftManager()
	{
		loadRooms();
		loadSpawns();
	}
	
	/**
	 * Retrieves a specific room from the dimensional rift data.<br>
	 * It looks up the room based on its type and unique ID.
	 * @param type The category or type of the dimensional rift.
	 * @param room The specific identifier for the room.
	 * @return The {@code DimensionalRiftRoom} object, or {@code null} if not found.
	 */
	public DimensionalRiftRoom getRoom(byte type, byte room)
	{
		return _rooms.get(type) == null ? null : _rooms.get(type).get(room);
	}
	
	/**
	 * Loads all dimensional rift rooms from the database.<br>
	 * It populates the {@code _rooms} map with data for each room type.<br>
	 * If an error occurs, it logs a warning to the logger.
	 */
	private void loadRooms()
	{
		try (Connection con = DatabaseFactory.getConnection();
			Statement s = con.createStatement();
			ResultSet rs = s.executeQuery("SELECT * FROM dimensional_rift"))
		{
			while (rs.next())
			{
				// 0 waiting room, 1 recruit, 2 soldier, 3 officer, 4 captain , 5 commander, 6 hero
				final byte type = rs.getByte("type");
				final byte room_id = rs.getByte("room_id");
				
				// coords related
				final int xMin = rs.getInt("xMin");
				final int xMax = rs.getInt("xMax");
				final int yMin = rs.getInt("yMin");
				final int yMax = rs.getInt("yMax");
				final int z1 = rs.getInt("zMin");
				final int z2 = rs.getInt("zMax");
				final int xT = rs.getInt("xT");
				final int yT = rs.getInt("yT");
				final int zT = rs.getInt("zT");
				final boolean isBossRoom = rs.getByte("boss") > 0;
				_rooms.computeIfAbsent(type, k -> new HashMap<>(9));
				
				_rooms.get(type).put(room_id, new DimensionalRiftRoom(type, room_id, xMin, xMax, yMin, yMax, z1, z2, xT, yT, zT, isBossRoom));
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Can't load Dimension Rift zones. " + e.getMessage(), e);
		}
		
		final int typeSize = _rooms.keySet().size();
		int roomSize = 0;
		for (Map<Byte, DimensionalRiftRoom> room : _rooms.values())
		{
			roomSize += room.keySet().size();
		}
		
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + typeSize + " room types with " + roomSize + " rooms.");
	}
	
	/**
	 * Loads the dimensional rift spawn data from the XML configuration file.<br>
	 * This method parses {@code data/DimensionalRift.xml} to populate the {@code SpawnTable}.<br>
	 * It registers each spawn into its corresponding room and tracks the success count.
	 */
	public void loadSpawns()
	{
		int countGood = 0;
		int countBad = 0;
		try
		{
			final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
			factory.setValidating(false);
			factory.setIgnoringComments(true);
			
			final File file = new File(ServerConfig.DATAPACK_ROOT, "data/DimensionalRift.xml");
			if (!file.exists())
			{
				LOGGER.log(Level.WARNING, getClass().getSimpleName() + ": Couldn't find data/" + file.getName());
				return;
			}
			
			final Document document = factory.newDocumentBuilder().parse(file);
			NamedNodeMap attrs;
			byte type;
			byte roomId;
			int mobId;
			int x;
			int y;
			int z;
			int delay;
			int count;
			for (Node rift = document.getFirstChild(); rift != null; rift = rift.getNextSibling())
			{
				if ("rift".equalsIgnoreCase(rift.getNodeName()))
				{
					for (Node area = rift.getFirstChild(); area != null; area = area.getNextSibling())
					{
						if ("area".equalsIgnoreCase(area.getNodeName()))
						{
							attrs = area.getAttributes();
							type = Byte.parseByte(attrs.getNamedItem("type").getNodeValue());
							for (Node room = area.getFirstChild(); room != null; room = room.getNextSibling())
							{
								if ("room".equalsIgnoreCase(room.getNodeName()))
								{
									attrs = room.getAttributes();
									roomId = Byte.parseByte(attrs.getNamedItem("id").getNodeValue());
									for (Node spawn = room.getFirstChild(); spawn != null; spawn = spawn.getNextSibling())
									{
										if ("spawn".equalsIgnoreCase(spawn.getNodeName()))
										{
											attrs = spawn.getAttributes();
											mobId = Integer.parseInt(attrs.getNamedItem("mobId").getNodeValue());
											delay = Integer.parseInt(attrs.getNamedItem("delay").getNodeValue());
											count = Integer.parseInt(attrs.getNamedItem("count").getNodeValue());
											if (!_rooms.containsKey(type))
											{
												LOGGER.warning("Type " + type + " not found!");
											}
											else if (!_rooms.get(type).containsKey(roomId))
											{
												LOGGER.warning("Room " + roomId + " in Type " + type + " not found!");
											}
											
											for (int i = 0; i < count; i++)
											{
												final DimensionalRiftRoom riftRoom = _rooms.get(type).get(roomId);
												x = riftRoom.getRandomX();
												y = riftRoom.getRandomY();
												z = riftRoom.getTeleportCoorinates().getZ();
												if (_rooms.containsKey(type) && _rooms.get(type).containsKey(roomId))
												{
													final Spawn spawnDat = new Spawn(mobId);
													spawnDat.setAmount(1);
													spawnDat.setXYZ(x, y, z);
													spawnDat.setHeading(-1);
													spawnDat.setRespawnDelay(delay);
													SpawnTable.getInstance().addSpawn(spawnDat);
													_rooms.get(type).get(roomId).getSpawns().add(spawnDat);
													countGood++;
												}
												else
												{
													countBad++;
												}
											}
										}
									}
								}
							}
						}
					}
				}
			}
		}
		catch (Exception e)
		{
			LOGGER.log(Level.WARNING, "Error on loading dimensional rift spawns: " + e.getMessage(), e);
		}
		
		LOGGER.info(getClass().getSimpleName() + ": Loaded " + countGood + " dimensional rift spawns, " + countBad + " errors.");
	}
	
	/**
	 * Reloads all dimensional rift data from the configuration files.<br>
	 * This method clears existing rooms and spawns before reloading them.<br>
	 * It ensures that the current server state matches the latest settings.
	 */
	public void reload()
	{
		for (Map<Byte, DimensionalRiftRoom> rooms : _rooms.values())
		{
			for (DimensionalRiftRoom room : rooms.values())
			{
				room.getSpawns().clear();
			}
			
			rooms.clear();
		}
		
		_rooms.clear();
		loadRooms();
		loadSpawns();
	}
	
	/**
	 * Checks if the given coordinates are inside a Dimensional Rift zone.<br>
	 * It determines this by checking the room boundaries.
	 * @param x The X coordinate of the position.
	 * @param y The Y coordinate of the position.
	 * @param z The Z coordinate of the position.
	 * @param ignorePeaceZone If {@code true}, it ignores peace zone restrictions.
	 * @return {@code true} if the coordinates are within a rift zone, {@code false} otherwise.
	 */
	public boolean checkIfInRiftZone(int x, int y, int z, boolean ignorePeaceZone)
	{
		if (ignorePeaceZone)
		{
			return _rooms.get((byte) 0).get((byte) 1).checkIfInZone(x, y, z);
		}
		
		return _rooms.get((byte) 0).get((byte) 1).checkIfInZone(x, y, z) && !_rooms.get((byte) 0).get((byte) 0).checkIfInZone(x, y, z);
	}
	
	/**
	 * Checks if the given coordinates are inside a peace zone.<br>
	 * This method specifically checks against the default room area.
	 * @param x The x coordinate to check.
	 * @param y The y coordinate to check.
	 * @param z The z coordinate to check.
	 * @return {@code true} if the coordinates are in a peace zone, {@code false} otherwise.
	 */
	public boolean checkIfInPeaceZone(int x, int y, int z)
	{
		return _rooms.get((byte) 0).get((byte) 0).checkIfInZone(x, y, z);
	}
	
	/**
	 * Moves a player to the default waiting room.<br>
	 * This method uses the coordinates from the first room of type 0.
	 * @param player The {@code Player} object to teleport.
	 */
	public void teleportToWaitingRoom(Player player)
	{
		player.teleToLocation(getRoom((byte) 0, (byte) 0).getTeleportCoorinates());
	}
	
	/**
	 * Starts the dimensional rift for a party led by the specified player.<br>
	 * This method validates party requirements, item counts, and zone status.<br>
	 * It then consumes fragments and teleports the party into a random free room.
	 * @param player The {@code Player} who is attempting to start the rift.
	 * @param type The rift {@code byte} type identifier.
	 * @param npc The {@code Npc} used to display messages or HTML files.
	 */
	public synchronized void start(Player player, byte type, Npc npc)
	{
		boolean canPass = true;
		if (!player.isInParty())
		{
			showHtmlFile(player, "data/html/seven_signs/rift/NoParty.htm", npc);
			return;
		}
		
		final Party party = player.getParty();
		if (party.getLeaderObjectId() != player.getObjectId())
		{
			showHtmlFile(player, "data/html/seven_signs/rift/NotPartyLeader.htm", npc);
			return;
		}
		
		if (party.isInDimensionalRift())
		{
			handleCheat(player, npc);
			return;
		}
		
		if (party.getMemberCount() < GeneralConfig.RIFT_MIN_PARTY_SIZE)
		{
			final NpcHtmlMessage html = new NpcHtmlMessage(npc.getObjectId());
			html.setFile(player, "data/html/seven_signs/rift/SmallParty.htm");
			html.replace("%npc_name%", npc.getName());
			html.replace("%count%", Integer.toString(GeneralConfig.RIFT_MIN_PARTY_SIZE));
			player.sendPacket(html);
			return;
		}
		
		// max parties inside is rooms count - 1
		if (!isAllowedEnter(type))
		{
			player.sendMessage("Rift is full. Try later.");
			return;
		}
		
		for (Player p : party.getMembers())
		{
			if (!checkIfInPeaceZone(p.getX(), p.getY(), p.getZ()))
			{
				canPass = false;
				break;
			}
		}
		
		if (!canPass)
		{
			showHtmlFile(player, "data/html/seven_signs/rift/NotInWaitingRoom.htm", npc);
			return;
		}
		
		Item i;
		final int count = getNeededItems(type);
		for (Player p : party.getMembers())
		{
			i = p.getInventory().getItemByItemId(DIMENSIONAL_FRAGMENT_ITEM_ID);
			if (i == null)
			{
				canPass = false;
				break;
			}
			
			final long itemCount = i.getCount();
			if (itemCount > 0)
			{
				if (itemCount < count)
				{
					canPass = false;
					break;
				}
			}
			else
			{
				canPass = false;
				break;
			}
		}
		
		if (!canPass)
		{
			final NpcHtmlMessage html = new NpcHtmlMessage(npc.getObjectId());
			html.setFile(player, "data/html/seven_signs/rift/NoFragments.htm");
			html.replace("%npc_name%", npc.getName());
			html.replace("%count%", Integer.toString(count));
			player.sendPacket(html);
			return;
		}
		
		for (Player p : party.getMembers())
		{
			i = p.getInventory().getItemByItemId(DIMENSIONAL_FRAGMENT_ITEM_ID);
			if (!p.destroyItem(ItemProcessType.FEE, i, count, null, false))
			{
				final NpcHtmlMessage html = new NpcHtmlMessage(npc.getObjectId());
				html.setFile(player, "data/html/seven_signs/rift/NoFragments.htm");
				html.replace("%npc_name%", npc.getName());
				html.replace("%count%", Integer.toString(count));
				player.sendPacket(html);
				return;
			}
		}
		
		byte room;
		List<Byte> emptyRooms;
		do
		{
			emptyRooms = getFreeRooms(type);
			room = emptyRooms.get(Rnd.get(1, emptyRooms.size()) - 1);
		}
		
		// find empty room
		while (_rooms.get(type).get(room).isPartyInside());
		new DimensionalRift(party, type, room);
	}
	
	/**
	 * Stops all active timers for a specific rift.<br>
	 * This method cancels and clears the teleport and spawn tasks.<br>
	 * It ensures that no further actions occur for the provided {@code DimensionalRift}.
	 * @param d The {@code DimensionalRift} instance to shut down.
	 */
	public void killRift(DimensionalRift d)
	{
		if (d.getTeleportTimerTask() != null)
		{
			d.getTeleportTimerTask().cancel();
		}
		
		d.setTeleportTimerTask(null);
		
		if (d.getTeleportTimer() != null)
		{
			d.getTeleportTimer().cancel();
		}
		
		d.setTeleportTimer(null);
		
		if (d.getSpawnTimerTask() != null)
		{
			d.getSpawnTimerTask().cancel();
		}
		
		d.setSpawnTimerTask(null);
		
		if (d.getSpawnTimer() != null)
		{
			d.getSpawnTimer().cancel();
		}
		
		d.setSpawnTimer(null);
	}
	
	/**
	 * Calculates the number of items required to enter a specific rift.<br>
	 * It retrieves values from {@code GeneralConfig} based on the provided type.
	 * @param type The category of the rift.
	 * @return The amount of items needed for entry.
	 */
	private int getNeededItems(byte type)
	{
		switch (type)
		{
			case 1:
			{
				return GeneralConfig.RIFT_ENTER_COST_RECRUIT;
			}
			case 2:
			{
				return GeneralConfig.RIFT_ENTER_COST_SOLDIER;
			}
			case 3:
			{
				return GeneralConfig.RIFT_ENTER_COST_OFFICER;
			}
			case 4:
			{
				return GeneralConfig.RIFT_ENTER_COST_CAPTAIN;
			}
			case 5:
			{
				return GeneralConfig.RIFT_ENTER_COST_COMMANDER;
			}
			case 6:
			{
				return GeneralConfig.RIFT_ENTER_COST_HERO;
			}
			default:
			{
				throw new IndexOutOfBoundsException();
			}
		}
	}
	
	/**
	 * Displays an HTML file to a specific player.<br>
	 * This method sends an {@code NpcHtmlMessage} containing the specified file path.<br>
	 * It also replaces the {@code %npc_name%} placeholder with the name of the provided {@code Npc}.
	 * @param player The {@code Player} who will receive the HTML message.
	 * @param file The path of the HTML file to be displayed.
	 * @param npc The {@code Npc} whose name should be used in the HTML content.
	 */
	public void showHtmlFile(Player player, String file, Npc npc)
	{
		final NpcHtmlMessage html = new NpcHtmlMessage(npc.getObjectId());
		html.setFile(player, file);
		html.replace("%npc_name%", npc.getName());
		player.sendPacket(html);
	}
	
	/**
	 * Handles actions taken by a player who is caught cheating.<br>
	 * It displays a specific HTML message to the {@code Player}.<br>
	 * If the {@code Player} is not a GM, it logs a warning and applies a punishment.
	 * @param player The {@code Player} instance that was caught cheating.
	 * @param npc The {@code Npc} used to display the cheat message.
	 */
	public void handleCheat(Player player, Npc npc)
	{
		showHtmlFile(player, "data/html/seven_signs/rift/Cheater.htm", npc);
		if (!player.isGM())
		{
			LOGGER.warning(player + " was cheating in dimension rift area!");
			PunishmentManager.handleIllegalPlayerAction(player, "Warning!! Character " + player.getName() + " tried to cheat in dimensional rift.", GeneralConfig.DEFAULT_PUNISH);
		}
	}
	
	/**
	 * Checks if a player is allowed to enter a specific rift type.<br>
	 * This method verifies if there is at least one free room available.<br>
	 * It returns {@code true} if space is available and {@code false} otherwise.
	 * @param type The type of the dimensional rift to check.
	 * @return {@code true} if entry is allowed, {@code false} if all rooms are full.
	 */
	public boolean isAllowedEnter(byte type)
	{
		int count = 0;
		for (DimensionalRiftRoom room : _rooms.get(type).values())
		{
			if (room.isPartyInside())
			{
				count++;
			}
		}
		
		return (count < (_rooms.get(type).size() - 1));
	}
	
	/**
	 * Retrieves a list of available room IDs for a specific rift type.<br>
	 * It checks all rooms of the given {@code type} and filters out those that are currently occupied by a party.
	 * @param type The category or type of the dimensional rift.
	 * @return A {@code List<Byte>} containing the IDs of all free rooms.
	 */
	public List<Byte> getFreeRooms(byte type)
	{
		final List<Byte> list = new ArrayList<>();
		for (DimensionalRiftRoom room : _rooms.get(type).values())
		{
			if (!room.isPartyInside())
			{
				list.add(room.getRoom());
			}
		}
		
		return list;
	}
	
	private static class SingletonHolder
	{
		protected static final DimensionalRiftManager INSTANCE = new DimensionalRiftManager();
	}
}
