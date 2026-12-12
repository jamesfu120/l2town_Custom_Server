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
package quests.Q10556_ForgottenPowerStartOfFate;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.Id;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.npc.OnNpcMenuSelect;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

/**
 * Forgotten Power: Start of Fate (10556)
 * @author Altur
 */
public class Q10556_ForgottenPowerStartOfFate extends Quest
{
	// NPCs
	private static final int STIG = 34361;
	
	public Q10556_ForgottenPowerStartOfFate()
	{
		super(10556);
		addStartNpc(STIG);
		addTalkId(STIG);
		addCondNotRace(Race.ERTHEIA, "");
		addCondCompletedQuest("Q10555_ChargeTowardAntharas", "stig_q10556_02.htm");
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
		if (event.equals("stig_q10556_03.htm"))
		{
			if (qs.isCreated())
			{
				htmltext = event;
			}
		}
		else if (event.equals("quest_accept"))
		{
			if (qs.isCreated())
			{
				qs.startQuest();
				htmltext = getClassAwakeningHtml(player, "04");
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				htmltext = "stig_q10556_01.htm";
				break;
			}
			case State.STARTED:
			{
				htmltext = getClassAwakeningHtml(player, "05");
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
			default:
			{
				break;
			}
		}
		
		return htmltext;
	}
	
	@RegisterEvent(EventType.ON_NPC_MENU_SELECT)
	@RegisterType(ListenerRegisterType.NPC)
	@Id(STIG)
	public void onNpcMenuSelect(OnNpcMenuSelect event)
	{
		final QuestState qs = getQuestState(event.getTalker(), false);
		if ((qs == null) || !qs.isStarted() || (event.getAsk() != 10556))
		{
			return;
		}
		
		switch (event.getReply())
		{
			case 272: // Abelius' Power, Sigel Knight.
			case 273: // Sapyros' Power, Tyrr Warrior.
			case 274: // Kashnaga's Power, Othell Rogue.
			case 275: // Cranigg's Power, Yul Archer.
			case 276: // Naviarope's Power, Wynn Summoner.
			case 277: // Raister's Power, Iss Enchanter.
			case 278: // Soltkreig's Power, Feoh Wizard.
			case 279: // Lakcis' Power, Aeore Healer.
			{
				// BLOCKER: Retail sends the player into one of eight BalthusKnights.PowerOf* instance zones here.
				// That is where the actual class awakening and its item rewards happen.
				// None of those instance scripts exist in this branch, so the teleport is left out here.
				// Porting eight unrelated dungeons is out of scope for this quest's own dialogue and flow.
				break;
			}
			default:
			{
				break;
			}
		}
	}
	
	private String getClassAwakeningHtml(Player player, String page)
	{
		switch (player.getPlayerClass())
		{
			case SIGEL_KNIGHT:
			{
				return "stig_q10556_" + page + "a.htm";
			}
			case TYRR_WARRIOR:
			{
				return "stig_q10556_" + page + "b.htm";
			}
			case OTHELL_ROGUE:
			{
				return "stig_q10556_" + page + "c.htm";
			}
			case YUL_ARCHER:
			{
				return "stig_q10556_" + page + "d.htm";
			}
			case WYNN_SUMMONER:
			{
				return "stig_q10556_" + page + "e.htm";
			}
			case ISS_ENCHANTER:
			{
				return "stig_q10556_" + page + "f.htm";
			}
			case FEOH_WIZARD:
			{
				return "stig_q10556_" + page + "g.htm";
			}
			case AEORE_HEALER:
			{
				return "stig_q10556_" + page + "h.htm";
			}
			default:
			{
				return getNoQuestMsg(player);
			}
		}
	}
}
