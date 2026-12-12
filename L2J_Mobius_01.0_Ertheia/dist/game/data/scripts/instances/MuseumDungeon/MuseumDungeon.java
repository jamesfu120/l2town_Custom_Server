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
package instances.MuseumDungeon;

import java.util.List;

import org.l2jmobius.gameserver.entity.actor.Attackable;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.Id;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDeath;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

import quests.Q10327_IntruderWhoWantsTheBookOfGiants.Q10327_IntruderWhoWantsTheBookOfGiants;

/**
 * Defines the logic and behavior for the {@code MuseumDungeon} instance zone.<br>
 * This class handles specific scripts and mechanics unique to this dungeon.
 * @author Gladicek
 */
public class MuseumDungeon extends InstanceScript
{
	// NPCs
	private static final int PANTHEON = 32972;
	private static final int TOYRON = 33004;
	private static final int DESK = 33126;
	private static final int THIEF = 23121;
	
	// Items
	private static final int THE_WAR_OF_GODS_AND_GIANTS = 17575;
	
	// Misc
	private static final int TEMPLATE_ID = 182;
	
	private static final NpcStringId[] THIEF_SHOUT =
	{
		NpcStringId.YOU_LL_NEVER_LEAVE_WITH_THAT_BOOK,
		NpcStringId.FINALLY_I_THOUGHT_I_WAS_GOING_TO_DIE_WAITING
	};
	
	/**
	 * Initializes the {@code MuseumDungeon} instance script.<br>
	 * Sets up the required NPCs and interaction IDs for the dungeon.
	 */
	public MuseumDungeon()
	{
		super(TEMPLATE_ID);
		addStartNpc(PANTHEON);
		addFirstTalkId(DESK);
		addTalkId(PANTHEON, TOYRON);
		addAttackId(THIEF);
	}
	
	/**
	 * Handles specific script events for the Museum Dungeon.<br>
	 * This method processes the instance entry bypass.
	 * @param event The name of the event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} interacting with the script.
	 * @return The result of the super class method call.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.equals("enter_instance"))
		{
			enterInstance(player, npc, TEMPLATE_ID);
		}
		
		return null;
	}
	
	/**
	 * Handles specific timer events for the Museum Dungeon.<br>
	 * This method processes actions like spawning enemies and NPC dialogue.
	 * @param event The name of the timer event to trigger.
	 * @param npc The {@code Npc} involved in the event.
	 * @param player The {@code Player} interacting with the script.
	 */
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		final Instance world = player.getInstanceWorld();
		if (world != null)
		{
			switch (event)
			{
				case "TOYRON_FOLLOW":
				{
					npc.getAI().startFollow(player);
					break;
				}
				case "SPAWN_THIEFS_STAGE_1":
				{
					final List<Npc> thiefs = world.spawnGroup("thiefs");
					for (Npc thief : thiefs)
					{
						thief.setRunning();
						addAttackPlayerDesire(thief, player);
						thief.broadcastSay(ChatType.NPC_GENERAL, THIEF_SHOUT[getRandom(2)]);
					}
					
					final Npc toyron = world.getNpc(TOYRON);
					toyron.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.WHEN_DID_THEY_GET_IN_HERE);
					startScriptTimer("TOYRON_MSG_1", 2500, toyron, player);
					startScriptTimer("SKILL_MSG", 4500, toyron, player);
					break;
				}
				case "SPAWN_THIEFS_STAGE_2":
				{
					final List<Npc> thiefs = world.spawnGroup("thiefs");
					for (Npc thief : thiefs)
					{
						thief.setRunning();
					}
					break;
				}
				case "SKILL_MSG":
				{
					showOnScreenMsg(player, NpcStringId.USE_YOUR_SKILL_ATTACKS_AGAINST_THEM, ExShowScreenMessage.TOP_CENTER, 4500);
					break;
				}
				case "TOYRON_MSG_1":
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.YOUR_NORMAL_ATTACKS_AREN_T_WORKING);
					startScriptTimer("TOYRON_MSG_2", 2500, npc, player);
					break;
				}
				case "TOYRON_MSG_2":
				{
					npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.LOOKS_LIKE_ONLY_SKILL_BASED_ATTACKS_DAMAGE_THEM);
					break;
				}
			}
		}
	}
	
	/**
	 * This method is called when a {@code Player} enters the instance.<br>
	 * It initializes the dungeon state if it is the first time the player enters.<br>
	 * It also checks and updates quest progress for specific conditions.
	 * @param player The {@code Player} who entered the instance.
	 * @param instance The {@code Instance} being entered.
	 * @param firstEnter A boolean that is {@code true} if this is the first time the player enters.
	 */
	@Override
	protected void onEnter(Player player, Instance instance, boolean firstEnter)
	{
		super.onEnter(player, instance, firstEnter);
		
		final Attackable toyron = instance.getNpc(TOYRON).asAttackable();
		if (firstEnter)
		{
			// Set desk status
			final List<Npc> desks = instance.getNpcs(DESK);
			final Npc desk = desks.get(getRandom(desks.size()));
			desk.getVariables().set("book", true);
			
			// Set Toyron
			toyron.setRunning();
			toyron.setCanReturnToSpawnPoint(false);
		}
		
		final QuestState qs = player.getQuestState(Q10327_IntruderWhoWantsTheBookOfGiants.class.getSimpleName());
		if (qs != null)
		{
			if (qs.isCond(1))
			{
				showOnScreenMsg(player, NpcStringId.AMONG_THE_4_BOOKSHELVES_FIND_THE_ONE_CONTAINING_A_VOLUME_CALLED_THE_WAR_OF_GODS_AND_GIANTS, ExShowScreenMessage.TOP_CENTER, 4500);
			}
			else if (qs.isCond(2))
			{
				startScriptTimer("TOYRON_FOLLOW", 500, toyron, player);
				if (instance.getNpcs(THIEF).isEmpty())
				{
					startScriptTimer("SPAWN_THIEFS_STAGE_2", 500, player);
				}
			}
		}
	}
	
	/**
	 * Handles the dialogue for a player's first interaction with an {@code Npc}.<br>
	 * It checks the quest progress and returns the appropriate HTML text.
	 * @param npc The {@code Npc} that is being spoken to.
	 * @param player The {@code Player} who is initiating the conversation.
	 * @return The name of the HTML file to display as dialogue, or {@code null}.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		final Instance world = npc.getInstanceWorld();
		if (world == null)
		{
			return null;
		}
		
		String htmltext = null;
		final QuestState qs = player.getQuestState(Q10327_IntruderWhoWantsTheBookOfGiants.class.getSimpleName());
		if ((qs == null) || qs.isCond(2))
		{
			htmltext = "33126.html";
		}
		else if (qs.isCond(1))
		{
			if (npc.getVariables().getBoolean("book", false) && !hasQuestItems(player, THE_WAR_OF_GODS_AND_GIANTS))
			{
				qs.setCond(2);
				giveItems(player, THE_WAR_OF_GODS_AND_GIANTS, 1);
				showOnScreenMsg(player, NpcStringId.WATCH_OUT_YOU_ARE_BEING_ATTACKED, ExShowScreenMessage.TOP_CENTER, 4500);
				htmltext = "33126-01.html";
				
				final Npc toyron = world.getNpc(TOYRON);
				startScriptTimer("SPAWN_THIEFS_STAGE_1", 500, player);
				startScriptTimer("TOYRON_FOLLOW", 500, toyron, player);
			}
			else
			{
				htmltext = "33126-02.html";
			}
		}
		
		return htmltext;
	}
	
	/**
	 * Handles the logic when a player attacks an {@code Npc}.<br>
	 * This method triggers specific interactions between NPCs and players.<br>
	 * It manages combat intentions and quest timers.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Whether the attack comes from a summon.
	 * @param skill The {@code Skill} used for the attack.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		final Instance instance = npc.getInstanceWorld();
		if (instance != null)
		{
			final Npc toyron = instance.getNpc(TOYRON);
			if (!toyron.isInCombat())
			{
				toyron.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.ENOUGH_OF_THIS_COME_AT_ME);
				toyron.asAttackable().addDamageHate(npc, 0, 500);
				toyron.getAI().setIntentionAttack(npc);
				npc.asAttackable().addDamageHate(toyron, 0, 500);
				npc.getAI().setIntentionAttack(toyron);
				startScriptTimer("TOYRON_FOLLOW", 3000, toyron, attacker);
			}
		}
	}
	
	/**
	 * This method handles logic when a creature dies.<br>
	 * It checks if the player has completed specific quest conditions.<br>
	 * It updates the quest state and shows a message to the player.
	 * @param event The {@code OnCreatureDeath} event containing the target creature.
	 */
	@RegisterEvent(EventType.ON_CREATURE_DEATH)
	@RegisterType(ListenerRegisterType.NPC)
	@Id(THIEF)
	public void onCreatureKill(OnCreatureDeath event)
	{
		final Npc npc = event.getTarget().asNpc();
		final Instance world = npc.getInstanceWorld();
		if (world != null)
		{
			final Player player = world.getFirstPlayer();
			final QuestState qs = player.getQuestState(Q10327_IntruderWhoWantsTheBookOfGiants.class.getSimpleName());
			if ((qs != null) && qs.isCond(2) && world.getAliveNpcs(THIEF).isEmpty())
			{
				qs.setCond(3, true);
				showOnScreenMsg(player, NpcStringId.TALK_TO_TOYRON_TO_RETURN_TO_THE_MUSEUM_LOBBY, ExShowScreenMessage.TOP_CENTER, 4500);
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code MuseumDungeon} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new MuseumDungeon();
	}
}
