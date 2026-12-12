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
package quests.Q00714_SupportInstallingDefenseBattery1;

import java.util.Collection;

import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;

/**
 * |Support| Installing Defense Battery - 1 (714)
 * @author Altur
 */
public class Q00714_SupportInstallingDefenseBattery1 extends Quest
{
	// NPCs
	private static final int KEUCEREUS_MISSION_NPC = 19664;
	private static final int LAI = 34315;
	private static final int GERDT = 34316;
	private static final int KEUCEREUS_DEFENSE_BATTERY = 34312;
	
	// Items
	private static final int DEFENSE_BATTERY_DRIVE_SYSTEM = 47728;
	private static final int LOW_GRADE_KEUCEREUS_DEFENSE_SUPPLY_BOX = 47729;
	
	// Skills
	private static final int ACTIVATE_PROTECTION_BATTERY = 18731;
	
	// Misc
	private static final int MIN_LEVEL = 95;
	private static final int MAX_LEVEL = 99;
	
	public Q00714_SupportInstallingDefenseBattery1()
	{
		super(714);
		addStartNpc(KEUCEREUS_MISSION_NPC);
		addTalkId(KEUCEREUS_MISSION_NPC, LAI, GERDT);
		addSkillSeeId(KEUCEREUS_DEFENSE_BATTERY);
		registerQuestItems(DEFENSE_BATTERY_DRIVE_SYSTEM);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		String htmltext = null;
		if (event.equals("kd_blacksmith_rai_q0714_02.htm") || event.equals("kd_maestro_gerd_q0714_02.htm"))
		{
			if (qs.isCond(1) && !hasQuestItems(player, DEFENSE_BATTERY_DRIVE_SYSTEM))
			{
				giveItems(player, DEFENSE_BATTERY_DRIVE_SYSTEM, 1);
				showOnScreenMsg(player, NpcStringId.GO_UP_STAIRS_AND_ACTIVATE_THE_DEFENSE_BATTERY, ExShowScreenMessage.TOP_CENTER, 10000);
				qs.setCond(2, true);
				htmltext = event;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final int level = player.getLevel();
		String htmltext = getNoQuestMsg(player);
		switch (npc.getId())
		{
			case KEUCEREUS_MISSION_NPC:
			{
				// Retail grants this daily mission silently, through the invisible Keucereus mission NPC.
				if (qs.isCompleted() && qs.isNowAvailable())
				{
					qs.setState(State.CREATED);
				}
				
				if (qs.isCreated() && (level >= MIN_LEVEL) && (level <= MAX_LEVEL))
				{
					qs.startQuest();
				}
				
				htmltext = null;
				break;
			}
			case LAI:
			{
				if (qs.isStarted())
				{
					htmltext = hasQuestItems(player, DEFENSE_BATTERY_DRIVE_SYSTEM) ? "kd_blacksmith_rai_q0714_02.htm" : "kd_blacksmith_rai_q0714_01.htm";
				}
				break;
			}
			case GERDT:
			{
				if (qs.isStarted())
				{
					htmltext = hasQuestItems(player, DEFENSE_BATTERY_DRIVE_SYSTEM) ? "kd_maestro_gerd_q0714_02.htm" : "kd_maestro_gerd_q0714_01.htm";
				}
				break;
			}
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onSkillSee(Npc npc, Player caster, Skill skill, Collection<WorldObject> targets, boolean isSummon)
	{
		// Retail has no turn in step.
		// The player targets the Keucereus Defense Battery on the second floor and double clicks the drive system, which retail binds to the item skill Activate Protection Battery.
		// The three minute cast is the installation the journal describes, so the mission closes when that cast lands on the battery.
		// In this branch item 47728 already carries the handler and the skill, but skill 18731 declares no targetType, so the cast resolves onto the caster and never reaches the battery.
		// That gap is datapack data rather than code, and is written up in datapack/Q00714_stats_skills_18731_targetType.additions.txt.
		if ((skill.getId() != ACTIVATE_PROTECTION_BATTERY) || !targets.contains(npc))
		{
			return;
		}
		
		final QuestState qs = getQuestState(caster, false);
		if ((qs == null) || !qs.isCond(2))
		{
			return;
		}
		
		// This branch's own client dump shows a truncated reward preview (346215/312).
		// That is a display-only artifact of the quest journal, not an independent per-branch reward.
		// Floor(op_give_exp / 10000) reproduces it exactly (3462150762 / 10000 = 346215.0762).
		// The real reward is this quest's own UQD block (work/masterclass/714/off_homunculus_714_uqd_block.txt), matching 08.2_Homunculus and 09.2_ReturnOfTheQueenAnt.
		// Corrected in this audit pass -- see datapack/Q00714_KeucereusMissionNpc_19664_no_spawn_note.txt.
		addExpAndSp(caster, 3462150762L, 6924302);
		giveItems(caster, LOW_GRADE_KEUCEREUS_DEFENSE_SUPPLY_BOX, 1);
		qs.exitQuest(QuestFinishType.DAILY, true);
	}
}
