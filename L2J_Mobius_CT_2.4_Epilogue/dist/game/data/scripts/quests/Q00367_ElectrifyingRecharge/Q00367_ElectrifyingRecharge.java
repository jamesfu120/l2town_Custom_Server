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
package quests.Q00367_ElectrifyingRecharge;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * Electrifying Recharge! (367)
 * @author Adry_85, jurchiks, Mobius
 */
public class Q00367_ElectrifyingRecharge extends Quest
{
	// NPC
	private static final int LORAIN = 30673;
	
	// Monster
	private static final int CATHEROK = 21035;
	
	// Items
	private static final int TITAN_LAMP1 = 5875;
	private static final int TITAN_LAMP2 = 5876;
	private static final int TITAN_LAMP3 = 5877;
	private static final int TITAN_LAMP4 = 5878;
	private static final int TITAN_LAMP5 = 5879;
	private static final int BROKEN_TITAN_LAMP = 5880;
	
	// Misc
	private static final int MIN_LEVEL = 37;
	
	// Skill
	private static final Skill NPC_THUNDER_STORM = new SkillHolder(4072, 4).getSkill();
	
	public Q00367_ElectrifyingRecharge()
	{
		super(367, "Electrifying Recharge!");
		addStartNpc(LORAIN);
		addTalkId(LORAIN);
		addAttackId(CATHEROK);
		registerQuestItems(TITAN_LAMP1, TITAN_LAMP2, TITAN_LAMP3, TITAN_LAMP4, TITAN_LAMP5, BROKEN_TITAN_LAMP);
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
		switch (event)
		{
			case "researcher_lorain_q0367_03.htm":
			{
				qs.startQuest();
				giveItems(player, TITAN_LAMP1, 1);
				htmltext = event;
				break;
			}
			case "researcher_lorain_q0367_09.html":
			{
				htmltext = event;
				break;
			}
			case "researcher_lorain_q0367_08.html":
			{
				qs.exitQuest(true, true);
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		String htmltext = getNoQuestMsg(player);
		if (qs.isCreated())
		{
			htmltext = (player.getLevel() >= MIN_LEVEL) ? "researcher_lorain_q0367_01.htm" : "researcher_lorain_q0367_02.html";
		}
		else if (qs.isStarted())
		{
			if (!hasAtLeastOneQuestItem(player, TITAN_LAMP5, BROKEN_TITAN_LAMP))
			{
				htmltext = "researcher_lorain_q0367_04.html";
			}
			else if (hasQuestItems(player, BROKEN_TITAN_LAMP))
			{
				giveItems(player, TITAN_LAMP1, 1);
				takeItems(player, BROKEN_TITAN_LAMP, -1);
				htmltext = "researcher_lorain_q0367_05.html";
			}
			else if (hasQuestItems(player, TITAN_LAMP5))
			{
				final int itemId;
				switch (getRandom(14))
				{
					case 0:
					{
						itemId = 4553; // Greater Dye of STR <Str+1 Con-1>
						break;
					}
					case 1:
					{
						itemId = 4554; // Greater Dye of STR <Str+1 Dex-1>
						break;
					}
					case 2:
					{
						itemId = 4555; // Greater Dye of CON <Con+1 Str-1>
						break;
					}
					case 3:
					{
						itemId = 4556; // Greater Dye of CON <Con+1 Dex-1>
						break;
					}
					case 4:
					{
						itemId = 4557; // Greater Dye of DEX <Dex+1 Str-1>
						break;
					}
					case 5:
					{
						itemId = 4558; // Greater Dye of DEX <Dex+1 Con-1>
						break;
					}
					case 6:
					{
						itemId = 4559; // Greater Dye of INT <Int+1 Men-1>
						break;
					}
					case 7:
					{
						itemId = 4560; // Greater Dye of INT <Int+1 Wit-1>
						break;
					}
					case 8:
					{
						itemId = 4561; // Greater Dye of MEN <Men+1 Int-1>
						break;
					}
					case 9:
					{
						itemId = 4562; // Greater Dye of MEN <Men+1 Wit-1>
						break;
					}
					case 10:
					{
						itemId = 4563; // Greater Dye of WIT <Wit+1 Int-1>
						break;
					}
					case 11:
					{
						itemId = 4564; // Greater Dye of WIT <Wit+1 Men-1>
						break;
					}
					default:
					{
						itemId = 4445; // Dye of STR <Str+1 Con-3>
						break;
					}
				}
				
				rewardItems(player, itemId, 1);
				takeItems(player, TITAN_LAMP5, -1);
				giveItems(player, TITAN_LAMP1, 1);
				htmltext = "researcher_lorain_q0367_06.html";
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		if (npc.isScriptValue(367))
		{
			return;
		}
		
		QuestState qs = getQuestState(attacker, false);
		if ((qs == null) || !qs.isStarted())
		{
			return;
		}
		
		npc.setScriptValue(367);
		
		if ((NPC_THUNDER_STORM != null) //
			&& (NPC_THUNDER_STORM.getMpConsume() < npc.getCurrentMp()) // has enough MP
			&& (NPC_THUNDER_STORM.getHpConsume() < npc.getCurrentHp()) // has enough HP
			&& (npc.getSkillRemainingReuseTime(NPC_THUNDER_STORM.getReuseHashCode()) <= 0)) // no reuse delay
		{
			npc.setTarget(attacker);
			npc.doCast(NPC_THUNDER_STORM);
		}
		
		final Player luckyPlayer = getRandomPartyMember(attacker, npc);
		if (luckyPlayer == null)
		{
			return;
		}
		
		qs = getQuestState(luckyPlayer, false);
		if ((qs != null) && qs.isStarted() && !hasQuestItems(luckyPlayer, TITAN_LAMP5))
		{
			final int random = getRandom(37);
			if (random == 0)
			{
				if (hasQuestItems(luckyPlayer, TITAN_LAMP1))
				{
					giveItems(luckyPlayer, TITAN_LAMP2, 1);
					takeItems(luckyPlayer, TITAN_LAMP1, -1);
					playSound(luckyPlayer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
				}
				else if (hasQuestItems(luckyPlayer, TITAN_LAMP2))
				{
					giveItems(luckyPlayer, TITAN_LAMP3, 1);
					takeItems(luckyPlayer, TITAN_LAMP2, -1);
					playSound(luckyPlayer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
				}
				else if (hasQuestItems(luckyPlayer, TITAN_LAMP3))
				{
					giveItems(luckyPlayer, TITAN_LAMP4, 1);
					takeItems(luckyPlayer, TITAN_LAMP3, -1);
					playSound(luckyPlayer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
				}
				else if (hasQuestItems(luckyPlayer, TITAN_LAMP4))
				{
					giveItems(luckyPlayer, TITAN_LAMP5, 1);
					takeItems(luckyPlayer, TITAN_LAMP4, -1);
					luckyPlayer.getQuestState(getName()).setCond(2, true);
				}
			}
			else if ((random == 1) && !hasQuestItems(luckyPlayer, BROKEN_TITAN_LAMP))
			{
				giveItems(luckyPlayer, BROKEN_TITAN_LAMP, 1);
				takeItems(luckyPlayer, -1, TITAN_LAMP1, TITAN_LAMP2, TITAN_LAMP3, TITAN_LAMP4);
				playSound(luckyPlayer, QuestSound.ITEMSOUND_QUEST_MIDDLE);
			}
		}
	}
}
