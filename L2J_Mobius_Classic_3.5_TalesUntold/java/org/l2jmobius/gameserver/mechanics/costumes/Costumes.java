/*
 * Copyright (c) 2013 L2jMobius
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be
 * included in all copies or substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY,
 * WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR
 * IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package org.l2jmobius.gameserver.mechanics.costumes;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Collectors;

import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import org.l2jmobius.commons.database.DatabaseFactory;
import org.l2jmobius.commons.util.Rnd;
import org.l2jmobius.gameserver.data.sql.CostumeTable;
import org.l2jmobius.gameserver.data.xml.CostumesCollectionData;
import org.l2jmobius.gameserver.data.xml.CostumesCollectionSkillsData;
import org.l2jmobius.gameserver.data.xml.CostumesData;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PrivateStoreType;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.mechanics.events.Containers;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.events.listeners.ConsumerEventListener;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalType;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.costume.ExSendCostumeListFull;
import org.l2jmobius.gameserver.taskmanagers.AttackStanceTaskManager;

/**
 * Manages the logic and data for player costumes within the game.<br>
 * This class handles costume loading, equipping, and related mechanics.
 * @author GolbergSoft, Mobius, Liamxroy
 */
public class Costumes
{
	private static final Logger LOGGER = Logger.getLogger(Costumes.class.getName());
	
	private final Map<Integer, Costume> _costumes = new HashMap<>(159);
	private final EnumMap<CostumeGrade, Set<Costume>> _costumesGrade = new EnumMap<>(CostumeGrade.class);
	private final Map<Integer, CostumeCollection> _collections = new HashMap<>(12);
	private final Map<Integer, Set<Skill>> _stackedBonus = new HashMap<>(12);
	private final CostumesData _costumeParser;
	private final CostumesCollectionData _collectionParser;
	private final CostumesCollectionSkillsData _stackBonusParser;
	
	/**
	 * Initializes the {@code Costumes} class.<br>
	 * This constructor sets up all necessary parsers for costumes and collections.<br>
	 * It also registers the login event listener and triggers the initial data load.
	 */
	protected Costumes()
	{
		_costumeParser = new CostumesData(_costumes, _costumesGrade);
		_collectionParser = new CostumesCollectionData(getCollections());
		_stackBonusParser = new CostumesCollectionSkillsData(_stackedBonus);
		Containers.Global().addListener(new ConsumerEventListener(Containers.Players(), EventType.ON_PLAYER_LOGIN, (OnPlayerLogin event) -> onPlayLogin(event), this));
		load();
	}
	
	/**
	 * Loads all costume data from the configuration files.<br>
	 * This method parses costumes, collections, and stack bonuses.<br>
	 * It logs the total number of items loaded to the server log.
	 */
	public void load()
	{
		_costumeParser.parseCostumeDocument();
		_collectionParser.parseCollectionDocument();
		_stackBonusParser.parseCollectionStackBonusDocument();
		final String simpleName = getClass().getSimpleName();
		LOGGER.info(simpleName + ": Loaded " + _costumes.size() + " costumes.");
		LOGGER.info(simpleName + ": Loaded " + _costumesGrade.size() + " costumes grade.");
		LOGGER.info(simpleName + ": Loaded " + getCollections().size() + " collections.");
		LOGGER.info(simpleName + ": Loaded " + _stackedBonus.size() + " collections skills.");
	}
	
	/**
	 * Handles the logic when a player logs into the game.<br>
	 * This method processes costume collections and updates the player's skills.<br>
	 * It also sends a full costume list packet to the client.
	 * @param event The {@code OnPlayerLogin} event containing the player data.
	 */
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayLogin(OnPlayerLogin event)
	{
		final Player player = event.getPlayer();
		processCollections(player);
		player.sendPacket(new ExSendCostumeListFull());
		checkStackedEffects(player, 0);
		
		final CostumeCollectionData activeCollection = player.getActiveCostumeCollection();
		if (activeCollection != null)
		{
			final Integer activeCollectionId = activeCollection.getId();
			final CostumeCollection collection = getCollections().get(activeCollectionId);
			if (collection != null)
			{
				player.addSkill(collection.skill(), false);
			}
		}
	}
	
	/**
	 * Updates the skills for a {@code Player} based on their current costume collection amount.<br>
	 * This method compares the current bonus to the {@code previousStack}.<br>
	 * It removes old skills and adds new skills if the stack count has changed.
	 * @param player The {@code Player} whose skills need to be updated.
	 * @param previousStack The previous costume collection amount used for comparison.
	 */
	private void checkStackedEffects(Player player, int previousStack)
	{
		final int currentBonus = player.getCostumeCollectionAmount();
		if (currentBonus != previousStack)
		{
			final Set<Skill> previousSkills = _stackedBonus.get(previousStack);
			if (previousSkills != null)
			{
				previousSkills.forEach(skill -> player.removeSkill(skill, false));
			}
			
			final Set<Skill> currentSkills = _stackedBonus.get(currentBonus);
			if (currentSkills != null)
			{
				currentSkills.forEach(skill -> player.addSkill(skill, false));
			}
		}
	}
	
	/**
	 * Updates the active costume collection for a player.<br>
	 * This method checks if the {@code Player} owns all items in any available collection.<br>
	 * It activates the first valid collection found or removes the current one if requirements are no longer met.
	 * @param player The {@code Player} to update.
	 */
	public void processCollections(Player player)
	{
		final Map<Integer, CostumeTable> playerCostumes = loadPlayerCostumes(player);
		player.setCostumes(playerCostumes);
		
		boolean collectionAdded = false;
		for (CostumeCollection collection : getCollections().values())
		{
			if (hasAllCostumes(player, collection) && ((player.getActiveCostumeCollection() == null) || (player.getActiveCostumeCollection().getId() != collection.id())))
			{
				player.addCostumeCollection(collection.id());
				saveActiveCollection(player, collection);
				collectionAdded = true;
				break;
			}
		}
		
		if (!collectionAdded && (player.getActiveCostumeCollection() != null))
		{
			removeActiveCollection(player);
		}
	}
	
	/**
	 * Saves the currently active costume collection for a specific player.<br>
	 * This method updates the database record using the {@code player_id} and collection {@code id}.<br>
	 * It handles potential {@code SQLException} by logging a severe error message.
	 * @param player The {@code Player} object whose data is being saved.
	 * @param collection The {@code CostumeCollection} to be stored in the database.
	 */
	private void saveActiveCollection(Player player, CostumeCollection collection)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("REPLACE INTO character_costume_collection (player_id, id) VALUES (?, ?)"))
		{
			ps.setInt(1, player.getObjectId());
			ps.setInt(2, collection.id());
			ps.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "Failed to save active collection for player " + player.getObjectId(), e);
		}
	}
	
	/**
	 * Removes the active costume collections for a specific player.<br>
	 * This method deletes all entries from the database for the given {@code Player}.<br>
	 * It handles potential {@code SQLException} by logging an error message.
	 * @param player The {@code Player} whose collection data should be removed.
	 */
	private void removeActiveCollection(Player player)
	{
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("DELETE FROM character_costume_collection WHERE player_id = ?"))
		{
			ps.setInt(1, player.getObjectId());
			ps.executeUpdate();
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "Failed to remove active collection for player " + player.getObjectId(), e);
		}
	}
	
	/**
	 * Retrieves all costumes owned by a specific player from the database.<br>
	 * It populates a map where the key is the costume ID and the value is a {@code CostumeTable}.<br>
	 * If an error occurs during the database query, it logs the exception and returns an empty map.
	 * @param player The {@code Player} whose costumes need to be loaded.
	 * @return A {@code Map} containing the IDs and data of the player's costumes.
	 */
	private Map<Integer, CostumeTable> loadPlayerCostumes(Player player)
	{
		final Map<Integer, CostumeTable> costumes = new HashMap<>();
		final int objectId = player.getObjectId();
		try (Connection con = DatabaseFactory.getConnection();
			PreparedStatement ps = con.prepareStatement("SELECT id, amount, locked FROM character_costumes WHERE player_id = ?"))
		{
			ps.setInt(1, objectId);
			try (ResultSet rs = ps.executeQuery())
			{
				while (rs.next())
				{
					CostumeTable costume = new CostumeTable();
					costume.setPlayerId(objectId);
					costume.setId(rs.getInt("id"));
					costume.setAmount(rs.getLong("amount"));
					costume.setLocked(rs.getBoolean("locked"));
					costume.setNew(false);
					costumes.put(costume.getId(), costume);
				}
			}
		}
		catch (SQLException e)
		{
			LOGGER.log(Level.SEVERE, "Failed to load costumes for player " + objectId, e);
		}
		
		return costumes;
	}
	
	/**
	 * Searches for a specific child node within a parent node.<br>
	 * It iterates through all children to find the first match.
	 * @param parentNode The {@code Node} to search within.
	 * @param childName The name of the child node to find.
	 * @return The matching {@code Node} if found, or {@code null} otherwise.
	 */
	public static Node findChildNodeByName(Node parentNode, String childName)
	{
		final NodeList children = parentNode.getChildNodes();
		for (int i = 0; i < children.getLength(); i++)
		{
			final Node child = children.item(i);
			if (child.getNodeName().equals(childName))
			{
				return child;
			}
		}
		
		return null;
	}
	
	/**
	 * Parses the extraction cost from a given XML node.<br>
	 * It identifies all child nodes named {@code cost}.<br>
	 * Each valid node is converted into an {@code ItemHolder} object.
	 * @param extractNode The {@code Node} containing the cost information.
	 * @return A {@code Set} of {@code ItemHolder} objects representing the required items.
	 */
	public static Set<ItemHolder> parseExtractCost(Node extractNode)
	{
		final Set<ItemHolder> extractCost = new HashSet<>(extractNode.getChildNodes().getLength());
		final NodeList childNodes = extractNode.getChildNodes();
		for (int i = 0; i < childNodes.getLength(); i++)
		{
			final Node costNode = childNodes.item(i);
			if ("cost".equalsIgnoreCase(costNode.getNodeName()))
			{
				final NamedNodeMap costAttrs = costNode.getAttributes();
				extractCost.add(new ItemHolder(parseInteger(costAttrs, "id"), parseLong(costAttrs, "count")));
			}
		}
		
		return extractCost;
	}
	
	/**
	 * Converts the text content of child elements into a set of integers.<br>
	 * It iterates through all children of the provided {@code Node}.<br>
	 * Any non-numeric values are caught and printed to the console.
	 * @param node The {@code Node} containing the integer values to parse.
	 * @return A {@code Set<Integer>} containing the parsed numbers.
	 */
	public static Set<Integer> parseIntSet(Node node)
	{
		final Set<Integer> intSet = new HashSet<>();
		final NodeList children = node.getChildNodes();
		for (int i = 0; i < children.getLength(); i++)
		{
			final Node child = children.item(i);
			if (child.getNodeType() == Node.ELEMENT_NODE)
			{
				final String textContent = child.getTextContent();
				try
				{
					final int value = Integer.parseInt(textContent.trim());
					intSet.add(value);
				}
				catch (NumberFormatException e)
				{
					System.out.println("Failed to parse integer from node: " + textContent);
				}
			}
		}
		
		return intSet;
	}
	
	/**
	 * Retrieves an integer value from a specific attribute in a {@code NamedNodeMap}.<br>
	 * It looks up the node by its name and parses its text content.
	 * @param attrs The map of attributes to search within.
	 * @param name The name of the attribute to retrieve.
	 * @return The parsed integer value as an {@code int}.
	 */
	private static int parseInteger(NamedNodeMap attrs, String name)
	{
		return Integer.parseInt(attrs.getNamedItem(name).getNodeValue());
	}
	
	/**
	 * Retrieves a long value from an attribute in a {@code NamedNodeMap}.<br>
	 * It looks up the node by its name and parses its text content.
	 * @param attrs The map of attributes to search within.
	 * @param name The specific name of the attribute to retrieve.
	 * @return The parsed long value as a {@code long}.
	 */
	private static long parseLong(NamedNodeMap attrs, String name)
	{
		return Long.parseLong(attrs.getNamedItem(name).getNodeValue());
	}
	
	/**
	 * Retrieves a {@code Costume} object based on its unique identifier.<br>
	 * This method looks up the costume in the internal collection.
	 * @param id The unique integer ID of the costume to retrieve.
	 * @return The {@code Costume} associated with the provided {@code id}, or {@code null} if not found.
	 */
	public Costume getCostume(int id)
	{
		return _costumes.get(id);
	}
	
	/**
	 * Retrieves the {@code Skill} associated with a specific costume.<br>
	 * This method looks up the costume by its unique identifier.<br>
	 * It returns {@code null} if the costume does not exist.
	 * @param costumeId The unique ID of the costume to look up.
	 * @return The {@code Skill} object for the costume, or {@code null} if not found.
	 */
	public Skill getCostumeSkill(int costumeId)
	{
		final Costume costume = getCostume(costumeId);
		if (costume != null)
		{
			return costume.skill();
		}
		
		return null; // Or however you want to handle the null case.
	}
	
	/**
	 * Checks if the {@code Player} owns all costumes required for a specific collection.<br>
	 * It updates the player's active collections and skills based on ownership.<br>
	 * This method also refreshes stacked effects for the player.
	 * @param player The {@code Player} to check.
	 * @param id The unique identifier of the costume to verify.
	 */
	public void checkCostumeCollection(Player player, int id)
	{
		final int stackBonus = player.getCostumeCollectionAmount();
		getCollections().values().stream().filter(c -> c.costumes().contains(id)).forEach(c ->
		{
			if (hasAllCostumes(player, c))
			{
				player.addCostumeCollection(c.id());
			}
			else
			{
				player.removeCostumeCollection(c.id());
				if (player.getActiveCostumeCollection().getId() == c.id())
				{
					player.removeSkill(c.skill(), false);
				}
			}
		});
		checkStackedEffects(player, stackBonus);
	}
	
	/**
	 * Selects a random {@code Costume} based on the provided grades.<br>
	 * It filters all costumes by the specified {@code CostumeGrade} values.<br>
	 * If no costumes match the criteria, it returns {@code null}.
	 * @param grades The set of {@code CostumeGrade} types to include in the selection.
	 * @return A random {@code Costume} from the matching grades, or {@code null} if none are found.
	 */
	public Costume getRandomCostume(EnumSet<CostumeGrade> grades)
	{
		if (grades.isEmpty())
		{
			return null;
		}
		
		// Collect all costumes from the specified grades into a single set
		final Set<Costume> available = _costumesGrade.entrySet().stream().filter(entry -> grades.contains(entry.getKey())).flatMap(entry -> entry.getValue().stream()).collect(Collectors.toSet());
		if (available.isEmpty())
		{
			return null;
		}
		
		// Choose a random costume from the set.
		final int index = Rnd.get(available.size());
		return available.stream().skip(index).findFirst().orElse(null);
	}
	
	/**
	 * Checks if a {@code Player} owns every costume in a specific {@code CostumeCollection}.<br>
	 * It returns {@code true} if all required costumes are found.<br>
	 * It returns {@code false} if any costume is missing.
	 * @param player The {@code Player} to check.
	 * @param costumeCollection The {@code CostumeCollection} containing the required costumes.
	 * @return {@code true} if all costumes are owned, otherwise {@code false}.
	 */
	public boolean hasAllCostumes(Player player, CostumeCollection costumeCollection)
	{
		return costumeCollection.costumes().stream().map(id -> player.getCostume((Integer) id)) // Assuming costumes contains Integer IDs and getCostume accepts an Integer.
			.allMatch(costume -> costume != null); // Check if all costumes are not null, indicating the player has all costumes.
	}
	
	/**
	 * Checks if the player is in a valid state to perform costume actions.<br>
	 * This method verifies that the player is not dead, sitting, fishing, or in combat.<br>
	 * It also ensures the player is not currently using a private store or processing a transaction.
	 * @param player The {@code Player} object to check.
	 * @return {@code true} if the action can be performed, {@code false} otherwise.
	 */
	public boolean checkCostumeAction(Player player)
	{
		if (player.getPrivateStoreType() != PrivateStoreType.NONE)
		{
			player.sendPacket(SystemMessageId.CANNOT_USE_SEALBOOKS_AND_EVOLVE_OR_EXTRACT_TRANSFORMATIONS_WHILE_USING_A_PRIVATE_STORE_OR_PRIVATE_WORKSHOP);
			return false;
		}
		else if (player.isDead())
		{
			player.sendPacket(SystemMessageId.CANNOT_USE_SEALBOOKS_AND_EVOLVE_OR_EXTRACT_TRANSFORMATIONS_WHEN_DEAD);
			return false;
		}
		else if (player.hasAbnormalType(AbnormalType.TURN_STONE))
		{
			player.sendPacket(SystemMessageId.CANNOT_USE_SEALBOOKS_AND_EVOLVE_OR_EXTRACT_TRANSFORMATIONS_WHILE_PETRIFIED);
			return false;
		}
		else if (player.isFishing())
		{
			player.sendPacket(SystemMessageId.CANNOT_USE_SEALBOOKS_AND_EVOLVE_OR_EXTRACT_TRANSFORMATIONS_WHILE_FISHING);
			return false;
		}
		else if (player.isSitting())
		{
			player.sendPacket(SystemMessageId.CANNOT_USE_SEALBOOKS_AND_EVOLVE_OR_EXTRACT_TRANSFORMATIONS_WHILE_SITTING);
			return false;
		}
		else if (player.isMovementDisabled())
		{
			player.sendPacket(SystemMessageId.CANNOT_USE_SEALBOOKS_AND_EVOLVE_OR_EXTRACT_TRANSFORMATIONS_WHILE_FROZEN);
			return false;
		}
		else if (player.isProcessingTransaction())
		{
			player.sendPacket(SystemMessageId.CANNOT_USE_SEALBOOKS_AND_EVOLVE_OR_EXTRACT_TRANSFORMATIONS_DURING_EXCHANGE);
			return false;
		}
		else if (AttackStanceTaskManager.getInstance().hasAttackStanceTask(player))
		{
			player.sendPacket(SystemMessageId.CANNOT_USE_SEALBOOKS_AND_EVOLVE_OR_EXTRACT_TRANSFORMATIONS_DURING_A_BATTLE);
			return false;
		}
		
		return true;
	}
	
	/**
	 * Retrieves all loaded costume collections.
	 * @return a {@code Map} where the key is an {@code Integer} ID and the value is a {@code CostumeCollection}.
	 */
	public Map<Integer, CostumeCollection> getCollections()
	{
		return _collections;
	}
	
	/**
	 * Provides the singleton instance of the {@code Costumes} class.<br>
	 * Use this method to access the global costumes manager.
	 * @return The single instance of {@code Costumes}.
	 */
	public static Costumes getInstance()
	{
		return SingletonHolder.INSTANCE;
	}
	
	private static final class SingletonHolder
	{
		private static final Costumes INSTANCE = new Costumes();
	}
}
