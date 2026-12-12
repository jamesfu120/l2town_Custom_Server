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
package quests.Q00998_FallenAngelSelect;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.managers.ScriptManager;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;

import quests.Q00141_ShadowFoxPart3.Q00141_ShadowFoxPart3;
import quests.Q00142_FallenAngelRequestOfDawn.Q00142_FallenAngelRequestOfDawn;
import quests.Q00143_FallenAngelRequestOfDusk.Q00143_FallenAngelRequestOfDusk;

/**
 * Fallen Angel Select (998 - Custom)<br>
 * Bridges quest 141 to the dawn or dusk branch, 142 or 143.
 * @author Mobius
 */
public class Q00998_FallenAngelSelect extends Quest
{
	// NPC
	private static final int NATOOLS = 30894;
	
	// Misc
	private static final int MIN_LEVEL = 38;
	
	public Q00998_FallenAngelSelect()
	{
		super(998, "Protect the territory catapult!");
		setCustom(true);
		addStartNpc(NATOOLS);
		addTalkId(NATOOLS);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isStarted() || !canChoose(player))
		{
			return null;
		}
		
		switch (event)
		{
			case "30894-01.html":
			case "30894-02.html":
			case "30894-03.html":
			{
				return event;
			}
			case "dawn":
			{
				beginBranch(qs, player, Q00142_FallenAngelRequestOfDawn.class.getSimpleName());
				return null;
			}
			case "dusk":
			{
				beginBranch(qs, player, Q00143_FallenAngelRequestOfDusk.class.getSimpleName());
				return null;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		if (!getQuestState(player, true).isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		return canChoose(player) ? "30894-01.html" : "30894-00.html";
	}
	
	private void beginBranch(QuestState qs, Player player, String questName)
	{
		final Quest branch = ScriptManager.getInstance().getScript(questName);
		if (branch == null)
		{
			return;
		}
		
		branch.newQuestState(player);
		branch.notifyEvent("30894-01.html", null, player);
		qs.setState(State.COMPLETED);
	}
	
	// Natools only offers the choice to someone who finished 141 and has taken neither branch.
	private static boolean canChoose(Player player)
	{
		if (player.getLevel() < MIN_LEVEL)
		{
			return false;
		}
		
		final QuestState shadowFox = player.getQuestState(Q00141_ShadowFoxPart3.class.getSimpleName());
		if ((shadowFox == null) || !shadowFox.isCompleted())
		{
			return false;
		}
		
		return isUntouched(player, Q00142_FallenAngelRequestOfDawn.class.getSimpleName()) && isUntouched(player, Q00143_FallenAngelRequestOfDusk.class.getSimpleName());
	}
	
	private static boolean isUntouched(Player player, String questName)
	{
		final QuestState qs = player.getQuestState(questName);
		return (qs == null) || qs.isCreated();
	}
}
