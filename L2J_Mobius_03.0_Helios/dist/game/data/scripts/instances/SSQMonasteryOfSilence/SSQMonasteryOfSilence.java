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
package instances.SSQMonasteryOfSilence;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.AbnormalVisualEffect;
import org.l2jmobius.gameserver.mechanics.skill.SkillCaster;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.enums.Movie;

import quests.Q10295_SevenSignsSolinasTomb.Q10295_SevenSignsSolinasTomb;

/**
 * Defines the logic and behavior for the Monastery of Silence instance zone.<br>
 * This class handles the specific scripts required for this quest area.
 * @author Adry_85, Altur
 */
public class SSQMonasteryOfSilence extends InstanceScript
{
	// NPCs
	private static final int ELCADIA_INSTANCE = 32787;
	private static final int ERIS_EVIL_THOUGHTS = 32792;
	private static final int RELIC_GUARDIAN = 32803;
	private static final int RELIC_WATCHER1 = 32804;
	private static final int RELIC_WATCHER2 = 32805;
	private static final int RELIC_WATCHER3 = 32806;
	private static final int RELIC_WATCHER4 = 32807;
	private static final int ODD_GLOBE = 32815;
	private static final int TELEPORT_CONTROL_DEVICE1 = 32817;
	private static final int TELEPORT_CONTROL_DEVICE2 = 32818;
	private static final int TELEPORT_CONTROL_DEVICE3 = 32819;
	private static final int TELEPORT_CONTROL_DEVICE4 = 32820;
	private static final int GUARDIAN_STAFF = 18952;
	private static final int GUARDIAN_SWORD = 18953;
	private static final int GUARDIAN_SHIELD = 18954;
	private static final int GUARDIAN_SCROLL = 18955;
	
	// Skills
	private static final SkillHolder GREATER_BATTLE_HEAL = new SkillHolder(6730, 1); // Greater Battle Heal of Elcadia
	private static final SkillHolder[][] BLESSINGS =
	{
		{
			new SkillHolder(6714, 1), // Wind Walk of Elcadia
			new SkillHolder(6715, 1), // Haste of Elcadia
			new SkillHolder(6716, 1), // Might of Elcadia
			new SkillHolder(6718, 1), // Death Whisper of Elcadia
			new SkillHolder(6719, 1), // Guidance of Elcadia
			new SkillHolder(6720, 1), // Focus of Elcadia
		},
		{
			new SkillHolder(6721, 1), // Empower of Elcadia
			new SkillHolder(6722, 1), // Acumen of Elcadia
			new SkillHolder(6723, 1), // Concentration of Elcadia
			new SkillHolder(6725, 1), // Bless the Blood of Elcadia
			new SkillHolder(6727, 1), // Vampiric Rage of Elcadia
			new SkillHolder(6729, 1), // Resist Holy of Elcadia
		},
	};
	
	// Locations
	private static final Location CENTRAL_ROOM_LOC = new Location(85794, -249788, -8320);
	private static final Location SOUTH_WATCHERS_ROOM_LOC = new Location(85798, -246566, -8320);
	private static final Location WEST_WATCHERS_ROOM_LOC = new Location(82531, -249405, -8320);
	private static final Location EAST_WATCHERS_ROOM_LOC = new Location(88665, -249784, -8320);
	private static final Location NORTH_WATCHERS_ROOM_LOC = new Location(85792, -252336, -8320);
	private static final Location BACK_LOC = new Location(120710, -86971, -3392);
	
	// NpcString
	private static final NpcStringId[] ELCADIA_DIALOGS =
	{
		NpcStringId.IT_SEEMS_THAT_YOU_CANNOT_REMEMBER_TO_THE_ROOM_OF_THE_WATCHER_WHO_FOUND_THE_BOOK,
		NpcStringId.WE_MUST_SEARCH_HIGH_AND_LOW_IN_EVERY_ROOM_FOR_THE_READING_DESK_THAT_CONTAINS_THE_BOOK_WE_SEEK,
		NpcStringId.REMEMBER_THE_CONTENT_OF_THE_BOOKS_THAT_YOU_FOUND_YOU_CAN_T_TAKE_THEM_OUT_WITH_YOU
	};
	private static final NpcStringId[] ELCADIA_DIALOGS2 =
	{
		NpcStringId.TO_REMOVE_THE_BARRIER_YOU_MUST_FIND_THE_RELICS_THAT_FIT_THE_BARRIER_AND_ACTIVATE_THE_DEVICE,
	};
	
	// Misc
	private static final int TEMPLATE_ID = 151;
	
	/**
	 * Initializes the {@code SSQMonasteryOfSilence} instance script.<br>
	 * This constructor sets up the required NPCs and talk IDs for the zone.
	 */
	public SSQMonasteryOfSilence()
	{
		super(TEMPLATE_ID);
		addFirstTalkId(TELEPORT_CONTROL_DEVICE1, TELEPORT_CONTROL_DEVICE2, TELEPORT_CONTROL_DEVICE3, TELEPORT_CONTROL_DEVICE4, ERIS_EVIL_THOUGHTS);
		addStartNpc(ODD_GLOBE, TELEPORT_CONTROL_DEVICE1, TELEPORT_CONTROL_DEVICE2, TELEPORT_CONTROL_DEVICE3, TELEPORT_CONTROL_DEVICE4, ERIS_EVIL_THOUGHTS);
		addTalkId(ODD_GLOBE, ERIS_EVIL_THOUGHTS, RELIC_GUARDIAN, RELIC_WATCHER1, RELIC_WATCHER2, RELIC_WATCHER3, RELIC_WATCHER4, TELEPORT_CONTROL_DEVICE1, TELEPORT_CONTROL_DEVICE2, TELEPORT_CONTROL_DEVICE3, TELEPORT_CONTROL_DEVICE4, ERIS_EVIL_THOUGHTS);
	}
	
	/**
	 * Handles specific script events for the Monastery of Silence instance.<br>
	 * This method processes movements, movie triggers, and NPC behaviors based on the provided event string.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 * @return The result of the super class method if no specific logic is applied.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final Instance world = player.getInstanceWorld();
		if (world != null)
		{
			final Npc elcadia = world.getNpc(ELCADIA_INSTANCE);
			switch (event)
			{
				case "TELE2":
				{
					player.teleToLocation(CENTRAL_ROOM_LOC);
					elcadia.teleToLocation(CENTRAL_ROOM_LOC);
					startScriptTimer("START_MOVIE", 2000, npc, player);
					break;
				}
				case "EXIT":
				{
					cancelScriptTimer("FOLLOW", npc, player);
					cancelScriptTimer("BLESS", npc, player);
					world.finishInstance(0);
					break;
				}
				case "BACK":
				{
					player.teleToLocation(BACK_LOC);
					elcadia.teleToLocation(BACK_LOC);
					break;
				}
				case "EAST":
				{
					player.teleToLocation(EAST_WATCHERS_ROOM_LOC);
					elcadia.teleToLocation(EAST_WATCHERS_ROOM_LOC);
					break;
				}
				case "WEST":
				{
					player.teleToLocation(WEST_WATCHERS_ROOM_LOC);
					elcadia.teleToLocation(WEST_WATCHERS_ROOM_LOC);
					break;
				}
				case "NORTH":
				{
					player.teleToLocation(NORTH_WATCHERS_ROOM_LOC);
					elcadia.teleToLocation(NORTH_WATCHERS_ROOM_LOC);
					break;
				}
				case "SOUTH":
				{
					player.teleToLocation(SOUTH_WATCHERS_ROOM_LOC);
					elcadia.teleToLocation(SOUTH_WATCHERS_ROOM_LOC);
					break;
				}
				case "CENTER":
				{
					player.teleToLocation(CENTRAL_ROOM_LOC);
					elcadia.teleToLocation(CENTRAL_ROOM_LOC);
					break;
				}
			}
		}
		
		return null;
	}
	
	/**
	 * Handles the timers of the Monastery of Silence instance.<br>
	 * This method makes Elcadia follow and bless the player, and plays the opening movie.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} who triggered the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		if (player.getInstanceWorld() != null)
		{
			switch (event)
			{
				case "START_MOVIE":
				{
					playMovie(player, Movie.SSQ2_HOLY_BURIAL_GROUND_OPENING);
					break;
				}
				case "FOLLOW":
				{
					if (npc == null)
					{
						return;
					}
					
					npc.setRunning();
					npc.getAI().startFollow(player);
					if (player.isInCombat())
					{
						npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THE_GUARDIAN_OF_THE_SEAL_DOESN_T_SEEM_TO_GET_INJURED_AT_ALL_UNTIL_THE_BARRIER_IS_DESTROYED);
					}
					else
					{
						final QuestState qs = player.getQuestState(Q10295_SevenSignsSolinasTomb.class.getSimpleName());
						if ((qs != null) && (qs.getCond() < 2) && !qs.isCompleted())
						{
							npc.broadcastSay(ChatType.NPC_GENERAL, getRandomEntry(ELCADIA_DIALOGS2));
						}
						else if (qs == null)
						{
							npc.broadcastSay(ChatType.NPC_GENERAL, getRandomEntry(ELCADIA_DIALOGS));
						}
					}
					
					// Retail heals her master below 60% of HP.
					if (player.getCurrentHp() < (player.getMaxHp() * 0.6))
					{
						SkillCaster.triggerCast(npc, player, GREATER_BATTLE_HEAL.getSkill());
					}
					
					startScriptTimer("FOLLOW", 10000, npc, player);
					break;
				}
				case "BLESS":
				{
					if (npc == null)
					{
						return;
					}
					
					// Retail blesses her master with one of two random sets every five minutes.
					for (SkillHolder skill : BLESSINGS[getRandom(BLESSINGS.length)])
					{
						SkillCaster.triggerCast(npc, player, skill.getSkill());
					}
					
					startScriptTimer("BLESS", 300000, npc, player);
					break;
				}
			}
		}
	}
	
	/**
	 * Handles logic when a {@code Player} enters the instance.<br>
	 * This method initializes specific NPCs and quest timers if it is the first time entering.<br>
	 * It also handles teleporting the player to an NPC on subsequent entries.
	 * @param player The {@code Player} who entered the instance.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean that is {@code true} if this is the player's first time entering.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		super.onEnter(player, instance, firstEnter);
		
		if (firstEnter)
		{
			final Npc elcadia = addSpawn(ELCADIA_INSTANCE, player, false, 0, false, player.getInstanceId());
			startScriptTimer("FOLLOW", 3000, elcadia, player);
			startScriptTimer("BLESS", 1000, elcadia, player);
			
			final Npc guardianStaff = player.getInstanceWorld().getNpc(GUARDIAN_STAFF);
			guardianStaff.getEffectList().startAbnormalVisualEffect(AbnormalVisualEffect.INVINCIBILITY);
			guardianStaff.setInvul(true);
			final Npc guardianSword = player.getInstanceWorld().getNpc(GUARDIAN_SWORD);
			guardianSword.getEffectList().startAbnormalVisualEffect(AbnormalVisualEffect.INVINCIBILITY);
			guardianSword.setInvul(true);
			final Npc guardianShield = player.getInstanceWorld().getNpc(GUARDIAN_SHIELD);
			guardianShield.getEffectList().startAbnormalVisualEffect(AbnormalVisualEffect.INVINCIBILITY);
			guardianShield.setInvul(true);
			final Npc guardianScroll = player.getInstanceWorld().getNpc(GUARDIAN_SCROLL);
			guardianScroll.getEffectList().startAbnormalVisualEffect(AbnormalVisualEffect.INVINCIBILITY);
			guardianScroll.setInvul(true);
		}
		else
		{
			final Npc elcadia = player.getInstanceWorld().getNpc(ELCADIA_INSTANCE);
			if (elcadia != null)
			{
				elcadia.teleToLocation(player);
				startScriptTimer("FOLLOW", 3000, elcadia, player);
				startScriptTimer("BLESS", 1000, elcadia, player);
			}
		}
	}
	
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return npc.getId() + ".html";
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * This method checks if the {@code Npc} is the {@code ODD_GLOBE}.<br>
	 * If it is, the player enters the instance.<br>
	 * Otherwise, it returns the default behavior.
	 * @param npc The {@code Npc} being interacted with.
	 * @param talker The {@code Player} who initiated the conversation.
	 * @return The result of the interaction as a {@code String}.
	 */
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		if (npc.getId() == ODD_GLOBE)
		{
			enterInstance(talker, npc, TEMPLATE_ID);
		}
		
		return super.onTalk(npc, talker);
	}
	
	/**
	 * This is the main entry point for the {@code SSQMonasteryOfSilence} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new SSQMonasteryOfSilence();
	}
}
