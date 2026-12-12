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
package ai.bosses.Baylor;

import java.util.List;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.instance.Door;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.entity.item.holders.ItemHolder;
import org.l2jmobius.gameserver.managers.InstanceManager;
import org.l2jmobius.gameserver.mechanics.script.InstanceScript;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.SystemMessageId;
import org.l2jmobius.gameserver.network.serverpackets.SocialAction;
import org.l2jmobius.gameserver.network.serverpackets.SystemMessage;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * This class manages the logic for the {@code Baylor} warzone instance zone.<br>
 * It handles the specific behaviors and scripts required for this encounter.
 * @author St3eT, CostyKiller
 */
public class BaylorWarzone extends InstanceScript
{
	// NPCs
	private static final int BAYLOR = 29213;
	private static final int BAYLOR_110 = 29380;
	private static final int PRISON_GUARD = 29217;
	private static final int PRISON_GUARD_110 = 29214;
	private static final int BENUSTA = 34542;
	private static final int INVISIBLE_NPC_1 = 29106;
	private static final int INVISIBLE_NPC_2 = 29108;
	private static final int INVISIBLE_NPC_3 = 29109;
	
	// Skills
	private static final SkillHolder INVIS_NPC_SOCIAL_SKILL = new SkillHolder(5401, 1);
	private static final SkillHolder BAYLOR_SOCIAL_SKILL = new SkillHolder(5402, 1);
	
	// Items
	private static final ItemHolder BENUSTAS_REWARD_BOX = new ItemHolder(81151, 1);
	private static final ItemHolder BENUSTAS_SHINING_REWARD_BOX = new ItemHolder(81452, 1);
	private static final ItemHolder BENUSTAS_REWARD_BOX_110 = new ItemHolder(81741, 1);
	
	// Locations
	private static final Location BATTLE_PORT = new Location(153567, 143319, -12736);
	
	// Misc
	private static final int[] TEMPLATE_IDS =
	{
		166, // lv. 105
		312, // lv. 110
	};
	
	/**
	 * Initializes the {@code BaylorWarzone} instance script.<br>
	 * This constructor sets up required NPCs and event listeners.<br>
	 * It registers the entrance portal and various spawn IDs.
	 */
	public BaylorWarzone()
	{
		super(TEMPLATE_IDS);
		addStartNpc(BENUSTA);
		addTalkId(BENUSTA);
		addInstanceCreatedId(TEMPLATE_IDS);
		addSpellFinishedId(INVISIBLE_NPC_1);
		addCreatureSeeId(INVISIBLE_NPC_1);
		addKillId(BAYLOR, BAYLOR_110);
	}
	
	/**
	 * Handles specific events triggered within the Baylor Warzone instance.<br>
	 * This method checks for requirements when a player attempts to enter the instance.<br>
	 * It validates party leadership, proximity, and cooldown timers.
	 * @param event The name of the event being triggered.
	 * @param npc The {@code Npc} associated with the event.
	 * @param player The {@code Player} who triggered the event.
	 * @return A {@code String} result or {@code null} if the action is blocked.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (event.contains("enterInstance"))
		{
			final int templateId = event.contains("110") ? TEMPLATE_IDS[1] : TEMPLATE_IDS[0];
			if (player.isInParty())
			{
				final Party party = player.getParty();
				if (!party.isLeader(player))
				{
					player.sendPacket(SystemMessageId.ONLY_A_PARTY_LEADER_CAN_MAKE_THE_REQUEST_TO_ENTER);
					return null;
				}
				
				if (player.isInCommandChannel())
				{
					player.sendPacket(SystemMessageId.YOU_CANNOT_ENTER_BECAUSE_YOU_DO_NOT_MEET_THE_REQUIREMENTS);
					return null;
				}
				
				final long currentTime = System.currentTimeMillis();
				final List<Player> members = party.getMembers();
				for (Player member : members)
				{
					if (!member.isInsideRadius3D(npc, 1000))
					{
						player.sendMessage("Player " + member.getName() + " must come closer.");
						return null;
					}
					
					for (int id : TEMPLATE_IDS)
					{
						if (currentTime < InstanceManager.getInstance().getInstanceTime(member, id))
						{
							final SystemMessage msg = new SystemMessage(SystemMessageId.SINCE_C1_ENTERED_ANOTHER_INSTANCE_ZONE_THEREFORE_YOU_CANNOT_ENTER_THIS_DUNGEON);
							msg.addString(member.getName());
							party.broadcastToPartyMembers(member, msg);
							return null;
						}
					}
				}
				
				for (Player member : members)
				{
					enterInstance(member, npc, templateId);
				}
			}
			else if (player.isGM())
			{
				enterInstance(player, npc, templateId);
			}
			else
			{
				player.sendPacket(SystemMessageId.YOU_ARE_NOT_CURRENTLY_IN_A_PARTY_SO_YOU_CANNOT_ENTER);
			}
		}
		
		return null;
	}
	
	/**
	 * Handles specific events triggered by the instance timer.<br>
	 * It manages camera movements, sound effects, and NPC behaviors based on the event name.<br>
	 * This method is responsible for sequencing the cinematic scenes of the Baylor Warzone.
	 * @param event The unique identifier for the timer event to execute.
	 * @param params The parameters of the timer event.
	 * @param npc The {@code Npc} entity that triggers or is affected by the event.
	 * @param player The {@code Player} involved in the current instance interaction.
	 */
	@Override
	public void onTimerEvent(String event, StatSet params, Npc npc, Player player)
	{
		if (event.equals("BATTLE_PORT"))
		{
			final Instance instance = params.getObject("instance", Instance.class);
			instance.getPlayers().forEach(p -> p.teleToLocation(BATTLE_PORT));
			instance.getDoors().forEach(Door::closeMe);
			return;
		}
		
		final Instance world = npc.getInstanceWorld();
		if (isInInstance(world))
		{
			switch (event)
			{
				case "START_SCENE_01":
				{
					specialCamera(world, npc, 2300, 0, 90, 2000, 3000, 2500, 0, 180, 1, 0, 1);
					playSound(world, "BS06_A");
					startScriptTimer("START_SCENE_02", 2000, npc);
					break;
				}
				case "START_SCENE_02":
				{
					specialCamera(world, npc, 10, 180, 0, 17000, 3000, 30000, 0, 20, 1, 0, 0);
					startScriptTimer("START_SCENE_03", 17000, npc);
					break;
				}
				case "START_SCENE_03":
				{
					specialCamera(world, npc, 15, 15, 0, 6000, 3000, 9000, 0, 10, 1, 0, 0);
					startScriptTimer("START_SCENE_04", 6000, npc);
					break;
				}
				case "START_SCENE_04":
				{
					specialCamera(world, npc, 5, 200, 0, 6000, 3000, 9000, 0, 10, 1, 0, 0);
					startScriptTimer("START_SCENE_05", 6000, npc);
					break;
				}
				case "START_SCENE_05":
				{
					specialCamera(world, npc, 5, 70, 0, 4000, 3000, 9000, 0, 10, 1, 0, 0);
					startScriptTimer("START_SCENE_06", 4000, npc);
					break;
				}
				case "START_SCENE_06":
				{
					specialCamera(world, npc, 200, 60, 0, 1000, 3000, 4000, 0, 6, 1, 0, 0);
					startScriptTimer("START_SCENE_07", 1000, npc);
					break;
				}
				case "START_SCENE_07":
				{
					specialCamera(world, npc, 500, 260, 0, 8000, 3000, 9000, 0, 10, 1, 0, 0);
					startScriptTimer("SPAWN_GUARD_1", 100, npc);
					startScriptTimer("SPAWN_GUARD_2", 2100, npc);
					startScriptTimer("SPAWN_GUARD_3", 4100, npc);
					startScriptTimer("SPAWN_GUARD_4", 6100, npc);
					startScriptTimer("START_SCENE_08", 8000, npc);
					break;
				}
				case "SPAWN_GUARD_1":
				{
					world.spawnGroup("PRISON_GUARD_GROUP_1");
					break;
				}
				case "SPAWN_GUARD_2":
				{
					world.spawnGroup("PRISON_GUARD_GROUP_2");
					break;
				}
				case "SPAWN_GUARD_3":
				{
					world.spawnGroup("PRISON_GUARD_GROUP_3");
					break;
				}
				case "SPAWN_GUARD_4":
				{
					world.spawnGroup("PRISON_GUARD_GROUP_4");
					break;
				}
				case "START_SCENE_08":
				{
					specialCamera(world, npc, 850, 260, 70, 2000, 3000, 5000, 0, 0, 1, 0, 0);
					startScriptTimer("START_SCENE_09", 2000, npc);
					break;
				}
				case "START_SCENE_09":
				{
					specialCamera(world, npc, 0, 260, 70, 1800, 3000, 2000, 0, 0, 1, 0, 0);
					startScriptTimer("START_SCENE_10", 1800, npc);
					startScriptTimer("START_SCENE_12", 1000, npc);
					break;
				}
				case "START_SCENE_10":
				{
					specialCamera(world, npc, 200, 20, 0, 100, 3000, 5000, 160, 15, 1, 0, 0);
					startScriptTimer("START_SCENE_11", 2000, npc);
					break;
				}
				case "START_SCENE_11":
				{
					specialCamera(world, npc, 100, 20, 0, 4000, 3000, 7000, 160, 10, 1, 0, 0);
					startScriptTimer("START_SCENE_14", 6500, npc);
					break;
				}
				case "START_SCENE_12":
				{
					int count = 0;
					for (Npc baylor : world.spawnGroup("BAYLOR"))
					{
						baylor.getVariables().set("is_after_you", count);
						baylor.disableCoreAI(true);
						baylor.setRandomAnimation(false);
						baylor.setRandomWalking(false);
						baylor.asAttackable().setCanReturnToSpawnPoint(false);
						count++;
					}
					
					startScriptTimer("START_SCENE_13", 300, npc);
					break;
				}
				case "START_SCENE_13":
				{
					final List<Npc> baylors = world.getAliveNpcs(world.getTemplateId() == TEMPLATE_IDS[0] ? BAYLOR : BAYLOR_110);
					baylors.forEach(baylor ->
					{
						startScriptTimer("BAYLOR_SOCIAL_SKILL", (baylor.getVariables().getInt("is_after_you") == 0 ? 14 : 16) * 1000, baylor);
						broadcastSocialAction(baylor, 1);
					});
					break;
				}
				case "START_SCENE_14":
				{
					world.getAliveNpcs(INVISIBLE_NPC_3).forEach(invisNpc ->
					{
						specialCamera(world, invisNpc, 45, 237, 0, 0, 3000, 5000, 0, 27, 1, 0, 1);
						startScriptTimer("START_SCENE_15", 1500, invisNpc);
					});
					
					world.getAliveNpcs(world.getTemplateId() == TEMPLATE_IDS[0] ? PRISON_GUARD : PRISON_GUARD_110).forEach(guard ->
					{
						final int random = getRandom(100);
						if (random >= 20)
						{
							broadcastSocialAction(guard, 2);
						}
						else if (random >= 40)
						{
							startScriptTimer("SOCIAL_ACTION", 250, guard);
						}
						else if (random >= 60)
						{
							startScriptTimer("SOCIAL_ACTION", 500, guard);
						}
						else if (random >= 80)
						{
							startScriptTimer("SOCIAL_ACTION", 700, guard);
						}
						else
						{
							startScriptTimer("SOCIAL_ACTION", 800, guard);
						}
					});
					break;
				}
				case "START_SCENE_15":
				{
					world.getAliveNpcs(INVISIBLE_NPC_3).forEach(invisNpc ->
					{
						specialCamera(world, invisNpc, 500, 212, 0, 1500, 3000, 3000, 357, 15, 1, 0, 1);
						startScriptTimer("START_SCENE_16", 1500, invisNpc);
					});
					
					startScriptTimer("NPC_DESPAWN", 3000, npc);
					break;
				}
				case "SOCIAL_ACTION":
				{
					broadcastSocialAction(npc, 2);
					break;
				}
				case "NPC_DESPAWN":
				{
					npc.deleteMe();
					break;
				}
				case "START_SCENE_16":
				{
					specialCamera(world, npc, 500, 212, 0, 1000, 3000, 3000, 357, 40, 1, 0, 0);
					startScriptTimer("START_SCENE_17", 1000, npc);
					break;
				}
				case "START_SCENE_17":
				{
					specialCamera(world, npc, 900, 212, 0, 1000, 3000, 3000, 357, 10, 1, 0, 0);
					startScriptTimer("START_SCENE_18", 2000, npc);
					break;
				}
				case "START_SCENE_18":
				{
					specialCamera(world, npc, 500, 212, 0, 3000, 3000, 15000, 357, 20, 1, 0, 0);
					startScriptTimer("START_SCENE_19", 7000, npc);
					break;
				}
				case "START_SCENE_19":
				{
					specialCamera(world, npc, 700, 212, 30, 1000, 7000, 2500, 357, 0, 1, 0, 0);
					break;
				}
				case "BAYLOR_SOCIAL_SKILL":
				{
					npc.doCast(BAYLOR_SOCIAL_SKILL.getSkill());
					npc.disableCoreAI(false);
					world.getAliveNpcs(INVISIBLE_NPC_1).forEach(invisNpc -> startScriptTimer("INVIS_NPC_SOCIAL_SKILL", 1300, invisNpc));
					break;
				}
				case "INVIS_NPC_SOCIAL_SKILL":
				{
					npc.doCast(INVIS_NPC_SOCIAL_SKILL.getSkill());
					break;
				}
			}
		}
	}
	
	/**
	 * This method is called when a spell finishes.<br>
	 * It checks if the current world is an instance.<br>
	 * If it is, it deletes specific NPCs and the current NPC.
	 * @param npc The {@code Npc} that cast the spell.
	 * @param player The {@code Player} who cast the spell.
	 * @param skill The {@code Skill} that was just completed.
	 */
	@Override
	public void onSpellFinished(Npc npc, Player player, Skill skill)
	{
		final Instance world = npc.getInstanceWorld();
		if (isInInstance(world))
		{
			world.getAliveNpcs(INVISIBLE_NPC_1, INVISIBLE_NPC_2, INVISIBLE_NPC_3).forEach(Npc::deleteMe);
			world.getAliveNpcs(world.getTemplateId() == TEMPLATE_IDS[0] ? PRISON_GUARD : PRISON_GUARD_110).forEach(guard -> guard.doDie(null));
			npc.deleteMe();
		}
	}
	
	/**
	 * This method is called when a new instance is created.<br>
	 * It initializes the timers for the Baylor Warzone zone.
	 * @param instance The {@code Instance} that was just created.
	 * @param player The {@code Player} who triggered the creation of the instance.
	 */
	@Override
	public void onInstanceCreated(Instance instance, Player player)
	{
		instance.getParameters().set("INITIAL_PARTY_MEMBERS", player.getParty() != null ? player.getParty().getMemberCount() : 1);
		instance.getParameters().set("ONE_BAYLOR_KILLED", false);
		final StatSet params = new StatSet();
		params.set("instance", instance);
		startScriptTimer("BATTLE_PORT", params, 3000, null, player);
	}
	
	/**
	 * This method is called when an {@code Npc} is killed.<br>
	 * It handles rewards and instance completion logic based on the kill.
	 * @param npc The {@code Npc} that was defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill was performed by a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final Instance world = npc.getInstanceWorld();
		if (isInInstance(world))
		{
			if (world.getParameters().getBoolean("ONE_BAYLOR_KILLED", false))
			{
				for (Player member : world.getPlayers())
				{
					giveItems(member, world.getTemplateId() == TEMPLATE_IDS[0] ? BENUSTAS_REWARD_BOX : BENUSTAS_REWARD_BOX_110);
				}
				
				final Party party = world.getFirstPlayer().getParty();
				final Player randomPlayer = party != null ? party.getRandomPlayer() : null;
				if ((randomPlayer != null) && (getRandom(100) < 80) && (world.getPlayersCount() == world.getParameters().getInt("INITIAL_PARTY_MEMBERS", 0)))
				{
					giveItems(randomPlayer, BENUSTAS_SHINING_REWARD_BOX);
				}
				
				world.finishInstance();
			}
			else
			{
				world.getParameters().set("ONE_BAYLOR_KILLED", true);
				world.setReenterTime();
			}
		}
	}
	
	/**
	 * This method is called when an {@code Npc} sees a {@code Creature}.<br>
	 * It checks if the creature is a {@code Player} and triggers a scene.<br>
	 * The script value of the {@code Npc} is updated to prevent repeated triggers.
	 * @param npc The {@code Npc} that performs the action.
	 * @param creature The {@code Creature} that was spotted.
	 */
	@Override
	public void onCreatureSee(Npc npc, Creature creature)
	{
		final Instance world = npc.getInstanceWorld();
		if (isInInstance(world) && creature.isPlayer() && npc.isScriptValue(0))
		{
			npc.setScriptValue(1);
			startScriptTimer("START_SCENE_01", 5000, npc);
		}
	}
	
	/**
	 * Sends a social action packet to all visible players.<br>
	 * This method identifies the {@code creature} and its specific {@code actionId}.<br>
	 * It iterates through all nearby {@code Player} objects to deliver the packet.
	 * @param creature The entity performing the action.
	 * @param actionId The unique identifier for the social action.
	 */
	private void broadcastSocialAction(Creature creature, int actionId)
	{
		final SocialAction action = new SocialAction(creature.getObjectId(), actionId);
		World.forEachVisibleObject(creature, Player.class, player -> player.sendPacket(action));
	}
	
	/**
	 * This is the entry point for the {@code BaylorWarzone} class.<br>
	 * It initializes a new instance of the script.
	 * @param args The command line arguments.
	 */
	public static void main(String[] args)
	{
		new BaylorWarzone();
	}
}
