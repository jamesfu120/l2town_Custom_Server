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
package quests.Q00697_SupportDefenseBatteryCraftingSupport2;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * |Support| Defense Battery Crafting Support - 2 (697)
 * @author Altur
 */
public class Q00697_SupportDefenseBatteryCraftingSupport2 extends Quest
{
	// NPCs
	private static final int KEUCEREUS_MISSION_NPC = 19664;
	private static final int ISHUMA = 34314;
	
	// Monsters
	private static final int EMBRYO_SPY = 24038;
	private static final int EMBRYO_SPECIAL_AGENT = 24041;
	
	// Items
	private static final int ASSASSINS_REMNANT = 47717;
	
	// Reward
	private static final int LOW_GRADE_KEUCEREUS_DEFENSE_SUPPLY_BOX = 47729;
	
	// Misc
	private static final int MIN_LEVEL = 95;
	
	public Q00697_SupportDefenseBatteryCraftingSupport2()
	{
		super(697);
		addStartNpc(KEUCEREUS_MISSION_NPC);
		addTalkId(KEUCEREUS_MISSION_NPC, ISHUMA);
		addKillId(EMBRYO_SPY, EMBRYO_SPECIAL_AGENT);
		registerQuestItems(ASSASSINS_REMNANT);
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		if (npc.getId() == KEUCEREUS_MISSION_NPC)
		{
			// Retail ships no dialogue for this mission.
			// The Keucereus mission window accepts it on this invisible NPC once the daily is available again and the player is level 95 or above.
			final QuestState qs = getQuestState(player, true);
			if (qs.isCompleted() && qs.isNowAvailable())
			{
				qs.setState(State.CREATED);
			}
			
			if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
			{
				qs.startQuest();
			}
			
			return null;
		}
		
		// Maestro Ishuma. Retail always opens the same menu here, gated only by his own busy/resting/under-attack state, which lives entirely in his own citizen AI script (ai_kd_maestro_ishuma) and has no equivalent in this port.
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1))
		{
			return getNoQuestMsg(player);
		}
		
		return "kd_maestro_ishuma_q0697_01.htm";
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1))
		{
			return null;
		}
		
		String htmltext = null;
		if (event.equals("kd_maestro_ishuma_q0697_02.htm"))
		{
			// Retail also starts Ishuma's own crafting timer and the periodic spy-embryo ambushes here, engine side; neither exists in this branch.
			htmltext = event;
		}
		else if (event.equals("confirm_battery_crafting"))
		{
			if (!hasQuestItems(player, ASSASSINS_REMNANT))
			{
				return "kd_maestro_ishuma_q0697_03a.htm";
			}
			
			if (player.getLevel() < MIN_LEVEL)
			{
				return getNoQuestLevelRewardMsg(player);
			}
			
			// Retail's citizen AI (ai_kd_maestro_ishuma) hands the player 1x Defensive Battery Bolt (47718) on this same ask, and this quest's own completion then deletes it a moment later; folded into this single step since nothing observes the item in between.
			takeItems(player, ASSASSINS_REMNANT, -1);
			addExpAndSp(player, 3462150762L, 6924302);
			giveItems(player, LOW_GRADE_KEUCEREUS_DEFENSE_SUPPLY_BOX, 1);
			qs.exitQuest(QuestFinishType.DAILY, true);
			htmltext = "kd_maestro_ishuma_q0697_03.htm";
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		executeForEachPlayer(player, npc, isSummon, true, false);
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			return;
		}
		
		// Retail hands the mark over unconditionally on every qualifying kill, no cap, no probability.
		giveItems(player, ASSASSINS_REMNANT, 1);
		playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
}
