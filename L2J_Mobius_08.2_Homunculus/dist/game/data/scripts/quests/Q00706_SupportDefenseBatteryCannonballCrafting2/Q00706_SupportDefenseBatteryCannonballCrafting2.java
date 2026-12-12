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
package quests.Q00706_SupportDefenseBatteryCannonballCrafting2;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * |Support| Defense Battery Cannonball Crafting - 2 (706)
 * @author Altur
 */
public class Q00706_SupportDefenseBatteryCannonballCrafting2 extends Quest
{
	// NPC
	private static final int KEUCEREUS_MISSION_NPC = 19664;
	
	// Monsters
	private static final int EMBRYO_SPY = 24038;
	private static final int EMBRYO_AIDE = 24039;
	private static final int EMBRYO_SPY_SOLDIER = 24040;
	private static final int EMBRYO_SPECIAL_AGENT = 24041;
	
	// Items
	private static final int DEFENSE_BATTERY_GUNPOWDER = 47726;
	private static final int LOW_GRADE_KEUCEREUS_DEFENSE_SUPPLY_BOX = 47729;
	
	// Misc
	private static final int MIN_LEVEL = 95;
	private static final int REQUIRED_COUNT = 25;
	
	public Q00706_SupportDefenseBatteryCannonballCrafting2()
	{
		super(706);
		addStartNpc(KEUCEREUS_MISSION_NPC);
		addTalkId(KEUCEREUS_MISSION_NPC);
		addKillId(EMBRYO_SPY, EMBRYO_AIDE, EMBRYO_SPY_SOLDIER, EMBRYO_SPECIAL_AGENT);
		registerQuestItems(DEFENSE_BATTERY_GUNPOWDER);
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		// Retail ships no dialogue for this mission.
		// The Keucereus mission window accepts it on this invisible NPC.
		// It fires once the daily is available again and the player is level 95 or above.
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
		
		if (giveItemRandomly(player, npc, DEFENSE_BATTERY_GUNPOWDER, 1, REQUIRED_COUNT, 1.0, true))
		{
			// Retail pays this mission out engine side, it has no turn in step.
			takeItems(player, DEFENSE_BATTERY_GUNPOWDER, REQUIRED_COUNT);
			addExpAndSp(player, 3462150762L, 6924302);
			giveItems(player, LOW_GRADE_KEUCEREUS_DEFENSE_SUPPLY_BOX, 1);
			qs.exitQuest(QuestFinishType.DAILY, true);
		}
	}
}
