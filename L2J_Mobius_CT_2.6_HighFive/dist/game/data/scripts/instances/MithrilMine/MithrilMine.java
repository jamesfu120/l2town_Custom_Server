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
package instances.MithrilMine;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;

import quests.Q10284_AcquisitionOfDivineSword.Q10284_AcquisitionOfDivineSword;

/**
 * Defines the logic and behavior for the {@code MithrilMine} instance zone.<br>
 * This class handles the specific scripts required for players entering this area.
 * @author Adry_85
 */
public class MithrilMine extends InstanceScript
{
	// NPCs
	private static final int KEGOR = 18846;
	private static final int MITHRIL_MILLIPEDE = 22766;
	private static final int KRUN = 32653;
	private static final int TARUN = 32654;
	
	// Item
	private static final int COLD_RESISTANCE_POTION = 15514;
	
	// Skill
	private static final SkillHolder BLESS_OF_SWORD = new SkillHolder(6286, 1);
	
	// Location
	private static final Location START_LOC = new Location(186852, -173492, -3763, 0);
	private static final Location[] MOB_SPAWNS =
	{
		new Location(185216, -184112, -3308, -15396),
		new Location(185456, -184240, -3308, -19668),
		new Location(185712, -184384, -3308, -26696),
		new Location(185920, -184544, -3308, -32544),
		new Location(185664, -184720, -3308, 27892)
	};
	
	// Misc
	private static final int TEMPLATE_ID = 138;
	
	/**
	 * Initializes the {@code MithrilMine} instance script.<br>
	 * Sets up the required NPCs and interaction IDs for this zone.
	 */
	public MithrilMine()
	{
		super(TEMPLATE_ID);
		addFirstTalkId(KEGOR);
		addKillId(KEGOR, MITHRIL_MILLIPEDE);
		addStartNpc(TARUN, KRUN);
		addTalkId(TARUN, KRUN, KEGOR);
	}
	
	/**
	 * Handles specific timer events for the Mithril Mine instance.<br>
	 * This method processes logic for buffs, timers, and finishing sequences.
	 * @param event The name of the timer event to trigger.
	 * @param npc The {@code Npc} object involved in the event.
	 * @param player The {@code Player} object interacting with the event.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "BUFF":
			{
				if ((player != null) && npc.isInsideRadius3D(player, 1000) && npc.isScriptValue(1) && !player.isDead())
				{
					npc.setTarget(player);
					npc.doCast(BLESS_OF_SWORD.getSkill());
				}
				
				startScriptTimer("BUFF", 30000, npc, player);
				break;
			}
			case "TIMER":
			{
				final Instance world = npc.getInstanceWorld();
				if (world != null)
				{
					for (Location loc : MOB_SPAWNS)
					{
						final Attackable spawnedMob = addSpawn(MITHRIL_MILLIPEDE, loc, false, 0, false, world.getId()).asAttackable();
						spawnedMob.setScriptValue(1);
						spawnedMob.setRunning();
						spawnedMob.getAI().setIntentionAttack(npc);
						spawnedMob.addDamageHate(npc, 0, 999999);
					}
				}
				break;
			}
			case "FINISH":
			{
				World.forEachVisibleObject(npc, Creature.class, knownChar ->
				{
					if (knownChar.getId() == KEGOR)
					{
						final Npc kegor = knownChar.asNpc();
						kegor.setScriptValue(2);
						kegor.setWalking();
						kegor.setTarget(player);
						kegor.getAI().setIntentionFollow(player);
						kegor.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.I_CAN_FINALLY_TAKE_A_BREATHER_BY_THE_WAY_WHO_ARE_YOU_HMM_I_THINK_I_KNOW_WHO_SENT_YOU);
					}
				});
				break;
			}
		}
	}
	
	/**
	 * This method is called when a {@code Player} enters the instance.<br>
	 * It teleports the player to the starting location.
	 * @param player The {@code Player} who entered the instance.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean that is {@code true} if this is the player's first time entering.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		player.teleToLocation(START_LOC, instance);
	}
	
	/**
	 * Handles the dialogue logic when a {@code Player} speaks to an {@code Npc} for the first time.<br>
	 * This method checks the quest progress of the {@code Q10284_AcquisitionOfDivineSword} quest.<br>
	 * It returns specific HTML files based on the current memo state or falls back to the default behavior.
	 * @param npc The {@code Npc} that is being spoken to.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A {@code String} representing the name of the dialogue file to display.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final QuestState qs = player.getQuestState(Q10284_AcquisitionOfDivineSword.class.getSimpleName());
		if (qs != null)
		{
			if (qs.isMemoState(2))
			{
				return npc.isScriptValue(0) ? "18846.html" : "18846-01.html";
			}
			else if (qs.isMemoState(3))
			{
				finishInstance(player, 0);
				giveAdena(player, 296425, true);
				addExpAndSp(player, 921805, 82230);
				qs.exitQuest(false, true);
				return "18846-03.html";
			}
		}
		
		return super.onFirstTalk(npc, player);
	}
	
	/**
	 * This method handles logic when an {@code Npc} is killed.<br>
	 * It checks the specific ID of the dead {@code Npc}.<br>
	 * It updates quest progress or finishes the instance based on the kill count.
	 * @param npc The {@code Npc} that was killed.
	 * @param player The {@code Player} who performed the kill.
	 * @param isSummon Indicates if the {@code Npc} was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			if (npc.getId() == KEGOR)
			{
				npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.HOW_COULD_I_FALL_IN_A_PLACE_LIKE_THIS);
				world.finishInstance(1);
			}
			else if (npc.isScriptValue(1))
			{
				final int count = world.getParameters().getInt("count", 0) + 1;
				world.setParameter("count", count);
				if (count >= 5)
				{
					final QuestState qs = player.getQuestState(Q10284_AcquisitionOfDivineSword.class.getSimpleName());
					if ((qs != null) && qs.isMemoState(2))
					{
						cancelScriptTimer("BUFF", npc, player);
						qs.setMemoState(3);
						qs.setCond(6, true);
						startScriptTimer("FINISH", 3000, npc, player);
						world.finishInstance();
					}
				}
			}
		}
	}
	
	/**
	 * Handles the logic when a {@code Player} interacts with an {@code Npc}.<br>
	 * This method checks quest progress and manages item rewards or instance entry.
	 * @param npc The {@code Npc} being interacted with.
	 * @param talker The {@code Player} who initiated the conversation.
	 * @return A {@code String} containing the HTML file to display, or {@code null}.
	 */
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		switch (npc.getId())
		{
			case TARUN:
			case KRUN:
			{
				final QuestState qs = talker.getQuestState(Q10284_AcquisitionOfDivineSword.class.getSimpleName());
				if ((qs != null) && qs.isMemoState(2))
				{
					if (!hasQuestItems(talker, COLD_RESISTANCE_POTION))
					{
						giveItems(talker, COLD_RESISTANCE_POTION, 1);
					}
					
					qs.setCond(4, true);
					enterInstance(talker, npc, TEMPLATE_ID);
				}
				break;
			}
			case KEGOR:
			{
				final QuestState qs = talker.getQuestState(Q10284_AcquisitionOfDivineSword.class.getSimpleName());
				if ((qs != null) && qs.isMemoState(2) && hasQuestItems(talker, COLD_RESISTANCE_POTION) && npc.isScriptValue(0))
				{
					takeItems(talker, COLD_RESISTANCE_POTION, -1);
					qs.setCond(5, true);
					npc.setScriptValue(1);
					startScriptTimer("TIMER", 3000, npc, talker);
					startScriptTimer("BUFF", 3500, npc, talker);
					return "18846-02.html";
				}
				break;
			}
		}
		
		return super.onTalk(npc, talker);
	}
	
	/**
	 * This is the entry point for the {@code MithrilMine} class.<br>
	 * It initializes a new instance of the script.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new MithrilMine();
	}
}
