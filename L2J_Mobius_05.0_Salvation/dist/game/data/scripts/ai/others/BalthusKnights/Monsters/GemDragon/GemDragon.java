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
package ai.others.BalthusKnights.Monsters.GemDragon;

import org.l2jmobius.gameserver.entity.actor.Creature;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.instancezone.Instance;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.Id;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.creature.OnCreatureDamageReceived;
import org.l2jmobius.gameserver.mechanics.events.returns.DamageReturn;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

import instances.BalthusKnights.AntharasNest;
import quests.Q10553_WhatMattersMoreThanAbility.Q10553_WhatMattersMoreThanAbility;
import quests.Q10555_ChargeAtAntharas.Q10555_ChargeAtAntharas;

/**
 * This class defines the artificial intelligence behavior for the {@code GemDragon} monster.<br>
 * It handles specific actions and logic for this creature within its respective instance.
 * @author Kazumi
 */
public final class GemDragon extends Script
{
	// NPCs
	private static final int STIG_MACH_FRIEND = 34366;
	
	// Monsters
	private static final int GEM_DRAGON = 24097;
	private static final int GEM_DRAGON_ANTHARAS = 24091;
	
	// Skills
	private static final double DAMAGE_BY_SKILL = 0.5d;
	private static final SkillHolder BALTHUS_KNIGHT_YOKE = new SkillHolder(32167, 1);
	private static final SkillHolder BALTHUS_KNIGHT_YOKE_RELEASE = new SkillHolder(32168, 1);
	
	/**
	 * Initializes the {@code GemDragon} monster configuration.<br>
	 * This constructor registers the required attack and spawn IDs.<br>
	 * It also sets up the kill IDs for specific boss encounters.
	 */
	public GemDragon()
	{
		addAttackId(GEM_DRAGON);
		addSpawnId(GEM_DRAGON, GEM_DRAGON_ANTHARAS);
		addKillId(GEM_DRAGON_ANTHARAS);
	}
	
	@Override
	public void onTimerEvent(String event, Npc npc, Player player)
	{
		switch (event)
		{
			case "CONTINUE_GEM_DRAGON":
			{
				ScriptManager.getInstance().getScript(AntharasNest.class.getSimpleName()).onEvent("continueGemDragonsAttack", npc, player);
				break;
			}
		}
	}
	
	/**
	 * Handles the logic when a player attacks an {@code Npc}.<br>
	 * It checks if the attacker is using a specific skill.<br>
	 * If no skill is used but the NPC is affected, it shows a message to the {@code Player}.
	 * @param npc The {@code Npc} being attacked.
	 * @param attacker The {@code Player} performing the attack.
	 * @param damage The amount of damage dealt.
	 * @param isSummon Indicates if the attack comes from a summon.
	 * @param skill The {@code Skill} used for the attack, which may be {@code null}.
	 */
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon, Skill skill)
	{
		if ((skill == null) && npc.isAffectedBySkill(BALTHUS_KNIGHT_YOKE))
		{
			showOnScreenMsg(attacker, NpcStringId.USE_A_SKILL_ON_THE_GEM_DRAGON, ExShowScreenMessage.TOP_CENTER, 5000, false);
		}
	}
	
	/**
	 * This method is called when an {@code Npc} is killed by a {@code Player}.<br>
	 * It checks if the player has completed specific quest conditions.<br>
	 * If requirements are met, it schedules a delayed event for the {@code AntharasNest} instance.
	 * @param npc The {@code Npc} that was killed.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the kill occurred via a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc.getId() == GEM_DRAGON_ANTHARAS)
		{
			final QuestState qs = killer.getQuestState(Q10555_ChargeAtAntharas.class.getSimpleName());
			if ((qs != null) && qs.isCond(2))
			{
				final Quest instance = ScriptManager.getInstance().getScript(AntharasNest.class.getSimpleName());
				if (instance != null)
				{
					// Four seconds before the nest continues the Gem Dragon attack.
					startScriptTimer("CONTINUE_GEM_DRAGON", 4000L, npc, killer);
				}
			}
		}
	}
	
	/**
	 * Handles damage received by a creature.<br>
	 * This method checks for specific quest conditions and skill effects.<br>
	 * It can modify the resulting damage or trigger special actions.
	 * @param event The {@code OnCreatureDamageReceived} event containing details about the attack.
	 * @return A {@code DamageReturn} object with modified values, or {@code null} if no changes occur.
	 */
	@RegisterEvent(EventType.ON_CREATURE_DAMAGE_RECEIVED)
	@RegisterType(ListenerRegisterType.NPC)
	@Id(GEM_DRAGON)
	public DamageReturn onCreatureDamageReceived(OnCreatureDamageReceived event)
	{
		final Creature target = event.getTarget();
		if (target.isNpc() && (event.getAttacker().isPlayer() || event.getAttacker().isSummon()))
		{
			final Player player = event.getAttacker().asPlayer();
			final Instance instance = player.getInstanceWorld();
			if ((instance != null) && (instance.getTemplateId() == 270))
			{
				final QuestState qs = player.getQuestState(Q10553_WhatMattersMoreThanAbility.class.getSimpleName());
				if ((qs != null) && qs.isCond(3))
				{
					if (event.getSkill() != null)
					{
						if (target.isAffectedBySkill(BALTHUS_KNIGHT_YOKE))
						{
							target.stopSkillEffects(BALTHUS_KNIGHT_YOKE.getSkill());
							target.doCast(BALTHUS_KNIGHT_YOKE_RELEASE.getSkill());
							return new DamageReturn(false, true, false, target.getMaxHp() * DAMAGE_BY_SKILL);
						}
						
						return new DamageReturn(false, true, false, target.getMaxHp() * DAMAGE_BY_SKILL);
					}
					
					if (target.isAffectedBySkill(BALTHUS_KNIGHT_YOKE))
					{
						return new DamageReturn(true, true, true, 0);
					}
				}
			}
			
			return null;
		}
		
		return null;
	}
	
	/**
	 * This method is called when an {@code Npc} spawns.<br>
	 * It initializes specific behaviors based on the NPC ID and instance type.<br>
	 * For example, it can trigger skills or set attack targets.
	 * @param npc The {@code Npc} that was just spawned.
	 */
	@Override
	public void onSpawn(Npc npc)
	{
		final Instance instance = npc.getInstanceWorld();
		switch (npc.getId())
		{
			case GEM_DRAGON:
			{
				if ((instance != null) && (instance.getTemplateId() == 270))
				{
					npc.doCast(BALTHUS_KNIGHT_YOKE.getSkill());
					npc.setRandomWalking(false);
				}
				break;
			}
			case GEM_DRAGON_ANTHARAS:
			{
				if ((instance != null) && (instance.getTemplateId() == 271) && (instance.getStatus() == 1))
				{
					final Npc stig = instance.getNpc(STIG_MACH_FRIEND);
					npc.asAttackable().addDamageHate(stig, 1, 99999);
					addAttackDesire(npc, stig);
				}
				break;
			}
		}
	}
	
	/**
	 * This is the entry point for the {@code GemDragon} class.<br>
	 * It initializes a new instance of the {@code GemDragon} object.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new GemDragon();
	}
}
