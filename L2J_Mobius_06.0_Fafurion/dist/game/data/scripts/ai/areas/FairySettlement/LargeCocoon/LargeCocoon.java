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
package ai.areas.FairySettlement.LargeCocoon;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Playable;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureAttacked;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.Script;

import quests.Q10305_UnstoppableFutileEfforts.Q10305_UnstoppableFutileEfforts;

/**
 * This class defines the artificial intelligence behavior for the {@code LargeCocoon} entity.<br>
 * It handles how the cocoon interacts with players and other actors within its area.
 * @author St3eT
 */
public class LargeCocoon extends Script
{
	// NPCs
	private static final int LARGE_COCOON = 32920;
	private static final int COCOON = 32919;
	private static final int LARGE_CONTAMINED_COCOON = 19394;
	private static final int COCOON_DESTROYER = 19294;
	private static final int FAIRY_WARRIOR = 22867;
	private static final int FAIRY_WARRIOR_HARD = 22870;
	private static final int FAIRY_ROGUE = 22875;
	private static final int FAIRY_ROGUE_HARD = 22878;
	private static final int FAIRY_KNIGHT = 22883;
	private static final int FAIRY_KNIGHT_HARD = 22886;
	private static final int FAIRY_SUMMONER = 22899;
	private static final int FAIRY_SUMMONER_HARD = 22902;
	private static final int FAIRY_WIZARD = 22891;
	private static final int FAIRY_WIZARD_HARD = 22894;
	private static final int FAIRY_WITCH = 22907;
	private static final int FAIRY_WITCH_HARD = 22910;
	
	/**
	 * Private constructor for the {@code LargeCocoon} class.<br>
	 * This constructor initializes the script by registering NPCs and events.
	 */
	private LargeCocoon()
	{
		addStartNpc(COCOON, LARGE_COCOON);
		addTalkId(COCOON, LARGE_COCOON);
		addFirstTalkId(COCOON, LARGE_COCOON);
		addSpawnId(COCOON, LARGE_COCOON);
		setCreatureAttackedId(this::onCreatureAttacked, LARGE_COCOON);
	}
	
	/**
	 * Handles specific events for the {@code LargeCocoon} script.<br>
	 * It processes attacks and powerful attacks to trigger spawns or quest notifications.
	 * @param event The name of the event to process.
	 * @param npc The {@code Npc} instance involved in the event.
	 * @param player The {@code Player} instance involved in the event.
	 * @return The result of the super class {@code onEvent} method.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "attack":
			{
				final OnCreatureAttacked attackEvent = new OnCreatureAttacked(player, npc, null);
				onCreatureAttacked(attackEvent);
				break;
			}
			case "attackPowerful":
			{
				// TODO: Quest 466 stuffs
				final Quest qs10305 = ScriptManager.getInstance().getScript(Q10305_UnstoppableFutileEfforts.class.getSimpleName());
				if (qs10305 != null)
				{
					qs10305.notifyEvent("NOTIFY_Q10305", npc, player);
				}
				
				if (getRandom(3) < 1)
				{
					addSpawn(LARGE_CONTAMINED_COCOON, npc.getX(), npc.getY(), npc.getZ(), npc.getHeading(), false, 30000);
				}
				else
				{
					switch (getRandom(6))
					{
						case 0:
						{
							addAttackPlayerDesire(addSpawn(FAIRY_WARRIOR_HARD, npc, false, 90000), player);
							addAttackPlayerDesire(addSpawn(FAIRY_ROGUE_HARD, npc, false, 90000), player);
							addAttackPlayerDesire(addSpawn(FAIRY_WIZARD_HARD, npc, false, 90000), player);
							break;
						}
						case 1:
						{
							addAttackPlayerDesire(addSpawn(FAIRY_KNIGHT_HARD, npc, false, 90000), player);
							addAttackPlayerDesire(addSpawn(FAIRY_WITCH_HARD, npc, false, 90000), player);
							addAttackPlayerDesire(addSpawn(FAIRY_SUMMONER_HARD, npc, false, 90000), player);
							break;
						}
						case 2:
						{
							addAttackPlayerDesire(addSpawn(FAIRY_WARRIOR_HARD, npc, false, 90000), player);
							addAttackPlayerDesire(addSpawn(FAIRY_WIZARD_HARD, npc, false, 90000), player);
							addAttackPlayerDesire(addSpawn(FAIRY_WITCH_HARD, npc, false, 90000), player);
							break;
						}
						case 3:
						{
							addAttackPlayerDesire(addSpawn(FAIRY_ROGUE_HARD, npc, false, 90000), player);
							addAttackPlayerDesire(addSpawn(FAIRY_WARRIOR_HARD, npc, false, 90000), player);
							addAttackPlayerDesire(addSpawn(FAIRY_ROGUE_HARD, npc, false, 90000), player);
							break;
						}
						case 4:
						{
							addAttackPlayerDesire(addSpawn(FAIRY_WIZARD_HARD, npc, false, 90000), player);
							addAttackPlayerDesire(addSpawn(FAIRY_SUMMONER_HARD, npc, false, 90000), player);
							addAttackPlayerDesire(addSpawn(FAIRY_WITCH_HARD, npc, false, 90000), player);
							break;
						}
						case 5:
						{
							addAttackPlayerDesire(addSpawn(FAIRY_KNIGHT_HARD, npc, false, 90000), player);
							addAttackPlayerDesire(addSpawn(FAIRY_KNIGHT_HARD, npc, false, 90000), player);
							addAttackPlayerDesire(addSpawn(FAIRY_WITCH_HARD, npc, false, 90000), player);
							break;
						}
					}
				}
				
				npc.deleteMe();
				break;
			}
		}
		
		return null;
	}
	
	/**
	 * This method handles the logic when an {@code Npc} is spawned.<br>
	 * It randomly spawns various fairy enemies and a cocoon destroyer around the location of the new {@code Npc}.
	 * @param npc The {@code Npc} instance that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		if (getRandom(3) < 1)
		{
			addSpawn(COCOON_DESTROYER, npc.getX() + 120, npc.getY(), npc.getZ(), npc.getHeading(), false, 0);
		}
		
		switch (getRandom(6))
		{
			case 0:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_WARRIOR, x + 270, y, z, heading, false, 0);
				addSpawn(FAIRY_ROGUE, x + 230, y, z, heading, false, 0);
				break;
			}
			case 1:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_KNIGHT, x + 270, y, z, heading, false, 0);
				addSpawn(FAIRY_ROGUE, x + 230, y, z, heading, false, 0);
				break;
			}
			case 2:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_WARRIOR, x + 270, y, z, heading, false, 0);
				addSpawn(FAIRY_KNIGHT, x + 230, y, z, heading, false, 0);
				break;
			}
			case 3:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_SUMMONER, x + 270, y, z, heading, false, 0);
				addSpawn(FAIRY_WARRIOR, x + 230, y, z, heading, false, 0);
				break;
			}
			case 4:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_WITCH, x + 270, y, z, heading, false, 0);
				addSpawn(FAIRY_SUMMONER, x + 230, y, z, heading, false, 0);
				break;
			}
			case 5:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_SUMMONER, x + 270, y, z, heading, false, 0);
				addSpawn(FAIRY_WITCH, x + 230, y, z, heading, false, 0);
				break;
			}
		}
		
		switch (getRandom(6))
		{
			case 0:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_ROGUE, x - 270, y, z, heading, false, 0);
				addSpawn(FAIRY_WARRIOR, x - 230, y, z, heading, false, 0);
				break;
			}
			case 1:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_KNIGHT, x - 270, y, z, heading, false, 0);
				addSpawn(FAIRY_ROGUE, x - 230, y, z, heading, false, 0);
				break;
			}
			case 2:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_WARRIOR, x - 270, y, z, heading, false, 0);
				addSpawn(FAIRY_KNIGHT, x - 230, y, z, heading, false, 0);
				break;
			}
			case 3:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_SUMMONER, x - 270, y, z, heading, false, 0);
				addSpawn(FAIRY_WIZARD, x - 230, y, z, heading, false, 0);
				break;
			}
			case 4:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_WITCH, x - 270, y, z, heading, false, 0);
				addSpawn(FAIRY_SUMMONER, x - 230, y, z, heading, false, 0);
				break;
			}
			case 5:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_WIZARD, x - 270, y, z, heading, false, 0);
				addSpawn(FAIRY_WITCH, x - 230, y, z, heading, false, 0);
				break;
			}
		}
		
		switch (getRandom(6))
		{
			case 0:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_ROGUE, x, y + 270, z, heading, false, 0);
				addSpawn(FAIRY_WARRIOR, x, y + 230, z, heading, false, 0);
				break;
			}
			case 1:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_KNIGHT, x, y + 270, z, heading, false, 0);
				addSpawn(FAIRY_ROGUE, x, y + 230, z, heading, false, 0);
				break;
			}
			case 2:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_WARRIOR, x, y + 270, z, heading, false, 0);
				addSpawn(FAIRY_KNIGHT, x, y + 230, z, heading, false, 0);
				break;
			}
			case 3:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_SUMMONER, x, y + 270, z, heading, false, 0);
				addSpawn(FAIRY_WIZARD, x, y + 230, z, heading, false, 0);
				break;
			}
			case 4:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_WITCH, x, y + 270, z, heading, false, 0);
				addSpawn(FAIRY_SUMMONER, x, y + 230, z, heading, false, 0);
				break;
			}
			case 5:
			{
				final int x = npc.getX();
				final int y = npc.getY();
				final int z = npc.getZ();
				final int heading = npc.getHeading();
				addSpawn(FAIRY_WIZARD, x, y + 270, z, heading, false, 0);
				addSpawn(FAIRY_WITCH, x, y + 230, z, heading, false, 0);
				break;
			}
		}
	}
	
	/**
	 * Handles the logic when a creature is attacked.<br>
	 * This method notifies specific quests and spawns new entities based on random chances.<br>
	 * The original NPC is deleted after these actions occur.
	 * @param event The {@code OnCreatureAttacked} event containing attacker and target data.
	 */
	public void onCreatureAttacked(OnCreatureAttacked event)
	{
		final Npc npc = event.getTarget().asNpc();
		final Playable playable = event.getAttacker().asPlayable();
		
		// TODO: Quest 466 stuffs
		final Quest qs10305 = ScriptManager.getInstance().getScript(Q10305_UnstoppableFutileEfforts.class.getSimpleName());
		if (qs10305 != null)
		{
			qs10305.notifyEvent("NOTIFY_Q10305", npc, playable.asPlayer());
		}
		
		if (getRandom(3) < 1)
		{
			addSpawn(LARGE_CONTAMINED_COCOON, npc.getX(), npc.getY(), npc.getZ(), npc.getHeading(), false, 30000);
		}
		else
		{
			switch (getRandom(6))
			{
				case 0:
				{
					addAttackPlayerDesire(addSpawn(FAIRY_WARRIOR, npc, false, 90000), playable);
					addAttackPlayerDesire(addSpawn(FAIRY_ROGUE, npc, false, 90000), playable);
					addAttackPlayerDesire(addSpawn(FAIRY_WIZARD, npc, false, 90000), playable);
					break;
				}
				case 1:
				{
					addAttackPlayerDesire(addSpawn(FAIRY_KNIGHT, npc, false, 90000), playable);
					addAttackPlayerDesire(addSpawn(FAIRY_WITCH, npc, false, 90000), playable);
					addAttackPlayerDesire(addSpawn(FAIRY_SUMMONER, npc, false, 90000), playable);
					break;
				}
				case 2:
				{
					addAttackPlayerDesire(addSpawn(FAIRY_WARRIOR, npc, false, 90000), playable);
					addAttackPlayerDesire(addSpawn(FAIRY_WIZARD, npc, false, 90000), playable);
					addAttackPlayerDesire(addSpawn(FAIRY_WITCH, npc, false, 90000), playable);
					break;
				}
				case 3:
				{
					addAttackPlayerDesire(addSpawn(FAIRY_ROGUE, npc, false, 90000), playable);
					addAttackPlayerDesire(addSpawn(FAIRY_WARRIOR, npc, false, 90000), playable);
					addAttackPlayerDesire(addSpawn(FAIRY_ROGUE, npc, false, 90000), playable);
					break;
				}
				case 4:
				{
					addAttackPlayerDesire(addSpawn(FAIRY_WIZARD, npc, false, 90000), playable);
					addAttackPlayerDesire(addSpawn(FAIRY_SUMMONER, npc, false, 90000), playable);
					addAttackPlayerDesire(addSpawn(FAIRY_WITCH, npc, false, 90000), playable);
					break;
				}
				case 5:
				{
					addAttackPlayerDesire(addSpawn(FAIRY_KNIGHT, npc, false, 90000), playable);
					addAttackPlayerDesire(addSpawn(FAIRY_KNIGHT, npc, false, 90000), playable);
					addAttackPlayerDesire(addSpawn(FAIRY_WITCH, npc, false, 90000), playable);
					break;
				}
			}
		}
		
		npc.deleteMe();
	}
	
	/**
	 * This method handles the first interaction between a {@code Player} and an {@code Npc}.<br>
	 * It returns the filename for the dialogue to be displayed.
	 * @param npc The {@code Npc} entity that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the path to the HTML dialogue file.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * This is the entry point for the {@code LargeCocoon} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new LargeCocoon();
	}
}
