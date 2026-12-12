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
package quests.Q00415_PathOfTheOrcMonk;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.item.Weapon;
import org.l2jmobius.gameserver.entity.item.type.WeaponType;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.serverpackets.SocialAction;

/**
 * Path Of The Orc Monk (415)
 */
public class Q00415_PathOfTheOrcMonk extends Quest
{
	// NPCs
	private static final int GANTAKI = 30587;
	private static final int ROSHEEK = 30590;
	private static final int KASMAN = 30501;
	private static final int TORUKU = 30591;
	
	// Items
	private static final int POMEGRANATE = 1593;
	private static final int LEATHER_POUCH_1 = 1594;
	private static final int LEATHER_POUCH_2 = 1595;
	private static final int LEATHER_POUCH_3 = 1596;
	private static final int LEATHER_POUCH_FULL_1 = 1597;
	private static final int LEATHER_POUCH_FULL_2 = 1598;
	private static final int LEATHER_POUCH_FULL_3 = 1599;
	private static final int KASHA_BEAR_CLAW = 1600;
	private static final int KASHA_BLADE_SPIDER_TALON = 1601;
	private static final int SCARLET_SALAMANDER_SCALE = 1602;
	private static final int FIERY_SPIRIT_SCROLL = 1603;
	private static final int ROSHEEK_LETTER = 1604;
	private static final int GANTAKI_LETTER_OF_RECOMMENDATION = 1605;
	private static final int FIG = 1606;
	private static final int LEATHER_POUCH_4 = 1607;
	private static final int LEATHER_POUCH_FULL_4 = 1608;
	private static final int VUKU_ORC_TUSK = 1609;
	private static final int RATMAN_FANG = 1610;
	private static final int LANG_KLIZARDMAN_TOOTH = 1611;
	private static final int FELIM_LIZARDMAN_TOOTH = 1612;
	private static final int IRON_WILL_SCROLL = 1613;
	private static final int TORUKU_LETTER = 1614;
	private static final int KHAVATARI_TOTEM = 1615;
	
	// Monsters
	private static final int FELIM_LIZARDMAN_WARRIOR = 20014;
	private static final int VUKU_ORC_FIGHTER = 20017;
	private static final int LANGK_LIZARDMAN_WARRIOR = 20024;
	private static final int RATMAN_WARRIOR = 20359;
	private static final int SCARLET_SALAMANDER = 20415;
	private static final int KASHA_BLADE_SPIDER = 20478;
	private static final int KASHA_BEAR = 20479;
	
	// Misc
	private static final String FIRST_ATTACKER = "FIRST_ATTACKER";
	
	public Q00415_PathOfTheOrcMonk()
	{
		super(415, "Path to a Monk");
		registerQuestItems(POMEGRANATE, LEATHER_POUCH_1, LEATHER_POUCH_2, LEATHER_POUCH_3, LEATHER_POUCH_FULL_1, LEATHER_POUCH_FULL_2, LEATHER_POUCH_FULL_3, KASHA_BEAR_CLAW, KASHA_BLADE_SPIDER_TALON, SCARLET_SALAMANDER_SCALE, FIERY_SPIRIT_SCROLL, ROSHEEK_LETTER, GANTAKI_LETTER_OF_RECOMMENDATION, FIG, LEATHER_POUCH_4, LEATHER_POUCH_FULL_4, VUKU_ORC_TUSK, RATMAN_FANG, LANG_KLIZARDMAN_TOOTH, FELIM_LIZARDMAN_TOOTH, IRON_WILL_SCROLL, TORUKU_LETTER);
		addStartNpc(GANTAKI);
		addTalkId(GANTAKI, ROSHEEK, KASMAN, TORUKU);
		addAttackId(FELIM_LIZARDMAN_WARRIOR, VUKU_ORC_FIGHTER, LANGK_LIZARDMAN_WARRIOR, RATMAN_WARRIOR, SCARLET_SALAMANDER, KASHA_BLADE_SPIDER, KASHA_BEAR);
		addKillId(FELIM_LIZARDMAN_WARRIOR, VUKU_ORC_FIGHTER, LANGK_LIZARDMAN_WARRIOR, RATMAN_WARRIOR, SCARLET_SALAMANDER, KASHA_BLADE_SPIDER, KASHA_BEAR);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState st = getQuestState(player, false);
		if (st == null)
		{
			return null;
		}
		
		final PlayerClass playerClass = player.getPlayerClass();
		final int level = player.getLevel();
		if (event.equals("30587-05.htm"))
		{
			if (playerClass != PlayerClass.ORC_FIGHTER)
			{
				return (playerClass == PlayerClass.ORC_MONK) ? "30587-02a.htm" : "30587-02.htm";
			}
			
			if (level < 19)
			{
				return "30587-03.htm";
			}
			
			if (hasQuestItems(player, KHAVATARI_TOTEM))
			{
				return "30587-04.htm";
			}
			
			return event;
		}
		
		if (event.equals("30587-06.htm"))
		{
			// Retail only offers this page behind the checks above, so repeat the whole gate here.
			if (!st.isCreated() || (playerClass != PlayerClass.ORC_FIGHTER) || (level < 19) || hasQuestItems(player, KHAVATARI_TOTEM))
			{
				return null;
			}
			
			st.startQuest();
			giveItems(player, POMEGRANATE, 1);
			return event;
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		final QuestState st = getQuestState(player, true);
		
		switch (st.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == GANTAKI)
				{
					htmltext = "30587-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				final int cond = st.getCond();
				switch (npc.getId())
				{
					case GANTAKI:
					{
						if (cond == 1)
						{
							htmltext = "30587-07.htm";
						}
						else if ((cond > 1) && (cond < 8))
						{
							htmltext = "30587-08.htm";
						}
						else if (cond == 8)
						{
							htmltext = "30587-09.htm";
							st.setCond(9, true);
							takeItems(player, ROSHEEK_LETTER, -1);
							giveItems(player, GANTAKI_LETTER_OF_RECOMMENDATION, 1);
						}
						else if (cond == 9)
						{
							htmltext = "30587-10.htm";
						}
						else if (cond > 9)
						{
							htmltext = "30587-11.htm";
						}
						break;
					}
					case ROSHEEK:
					{
						if (cond == 1)
						{
							htmltext = "30590-01.htm";
							st.setCond(2, true);
							takeItems(player, POMEGRANATE, -1);
							giveItems(player, LEATHER_POUCH_1, 1);
						}
						else if (cond == 2)
						{
							htmltext = "30590-02.htm";
						}
						else if (cond == 3)
						{
							htmltext = "30590-03.htm";
							st.setCond(4, true);
							takeItems(player, LEATHER_POUCH_FULL_1, -1);
							giveItems(player, LEATHER_POUCH_2, 1);
						}
						else if (cond == 4)
						{
							htmltext = "30590-04.htm";
						}
						else if (cond == 5)
						{
							htmltext = "30590-05.htm";
							st.setCond(6, true);
							takeItems(player, LEATHER_POUCH_FULL_2, -1);
							giveItems(player, LEATHER_POUCH_3, 1);
						}
						else if (cond == 6)
						{
							htmltext = "30590-06.htm";
						}
						else if (cond == 7)
						{
							htmltext = "30590-07.htm";
							st.setCond(8, true);
							takeItems(player, LEATHER_POUCH_FULL_3, -1);
							giveItems(player, FIERY_SPIRIT_SCROLL, 1);
							giveItems(player, ROSHEEK_LETTER, 1);
						}
						else if (cond == 8)
						{
							htmltext = "30590-08.htm";
						}
						else if (cond > 8)
						{
							htmltext = "30590-09.htm";
						}
						break;
					}
					case KASMAN:
					{
						if (cond == 9)
						{
							htmltext = "30501-01.htm";
							st.setCond(10, true);
							takeItems(player, GANTAKI_LETTER_OF_RECOMMENDATION, -1);
							giveItems(player, FIG, 1);
						}
						else if (cond == 10)
						{
							htmltext = "30501-02.htm";
						}
						else if ((cond == 11) || (cond == 12))
						{
							htmltext = "30501-03.htm";
						}
						else if (cond == 13)
						{
							htmltext = "30501-04.htm";
							takeItems(player, FIERY_SPIRIT_SCROLL, -1);
							takeItems(player, IRON_WILL_SCROLL, -1);
							takeItems(player, TORUKU_LETTER, -1);
							giveItems(player, KHAVATARI_TOTEM, 1);
							addExpAndSp(player, 3200, 3380);
							player.broadcastPacket(new SocialAction(player.getObjectId(), 3));
							st.exitQuest(true, true);
						}
						break;
					}
					case TORUKU:
					{
						if (cond == 10)
						{
							htmltext = "30591-01.htm";
							st.setCond(11, true);
							takeItems(player, FIG, -1);
							giveItems(player, LEATHER_POUCH_4, 1);
						}
						else if (cond == 11)
						{
							htmltext = "30591-02.htm";
						}
						else if (cond == 12)
						{
							htmltext = "30591-03.htm";
							st.setCond(13, true);
							takeItems(player, LEATHER_POUCH_FULL_4, -1);
							giveItems(player, IRON_WILL_SCROLL, 1);
							giveItems(player, TORUKU_LETTER, 1);
						}
						else if (cond == 13)
						{
							htmltext = "30591-04.htm";
						}
						break;
					}
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onAttack(Npc npc, Player player, int damage, boolean isPet)
	{
		// Retail voids the drop once a second attacker joins in, or once a non fist weapon lands a hit.
		// Breaking the weapon rule costs the drop, not the quest.
		final QuestState st = getQuestState(player, false);
		if ((st == null) || !st.isStarted())
		{
			return;
		}
		
		if (npc.isScriptValue(0))
		{
			if (!checkWeapon(player))
			{
				npc.setScriptValue(2);
			}
			else
			{
				npc.setScriptValue(1);
				npc.getVariables().set(FIRST_ATTACKER, player.getObjectId());
			}
		}
		else if (npc.isScriptValue(1) && ((npc.getVariables().getInt(FIRST_ATTACKER) != player.getObjectId()) || !checkWeapon(player)))
		{
			npc.setScriptValue(2);
		}
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isPet)
	{
		final QuestState st = getQuestState(player, false);
		if ((st == null) || !st.isStarted() || !npc.isScriptValue(1))
		{
			return;
		}
		
		switch (npc.getId())
		{
			case KASHA_BEAR:
			{
				if (st.isCond(2))
				{
					giveItems(player, KASHA_BEAR_CLAW, 1);
					if (getQuestItemsCount(player, KASHA_BEAR_CLAW) < 5)
					{
						playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					else
					{
						st.setCond(3, true);
						takeItems(player, KASHA_BEAR_CLAW, -1);
						takeItems(player, LEATHER_POUCH_1, -1);
						giveItems(player, LEATHER_POUCH_FULL_1, 1);
					}
				}
				break;
			}
			case KASHA_BLADE_SPIDER:
			{
				if (st.isCond(4))
				{
					giveItems(player, KASHA_BLADE_SPIDER_TALON, 1);
					if (getQuestItemsCount(player, KASHA_BLADE_SPIDER_TALON) < 5)
					{
						playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					else
					{
						st.setCond(5, true);
						takeItems(player, KASHA_BLADE_SPIDER_TALON, -1);
						takeItems(player, LEATHER_POUCH_2, -1);
						giveItems(player, LEATHER_POUCH_FULL_2, 1);
					}
				}
				break;
			}
			case SCARLET_SALAMANDER:
			{
				if (st.isCond(6))
				{
					giveItems(player, SCARLET_SALAMANDER_SCALE, 1);
					if (getQuestItemsCount(player, SCARLET_SALAMANDER_SCALE) < 5)
					{
						playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
					else
					{
						st.setCond(7, true);
						takeItems(player, SCARLET_SALAMANDER_SCALE, -1);
						takeItems(player, LEATHER_POUCH_3, -1);
						giveItems(player, LEATHER_POUCH_FULL_3, 1);
					}
				}
				break;
			}
			case FELIM_LIZARDMAN_WARRIOR:
			{
				if (st.isCond(11))
				{
					if (getQuestItemsCount(player, FELIM_LIZARDMAN_TOOTH) < 3)
					{
						giveItems(player, FELIM_LIZARDMAN_TOOTH, 1);
					}
					
					if ((getQuestItemsCount(player, FELIM_LIZARDMAN_TOOTH) >= 3) && (getQuestItemsCount(player, RATMAN_FANG) >= 3) && (getQuestItemsCount(player, LANG_KLIZARDMAN_TOOTH) >= 3) && (getQuestItemsCount(player, VUKU_ORC_TUSK) >= 3))
					{
						st.setCond(12, true);
						takeItems(player, VUKU_ORC_TUSK, -1);
						takeItems(player, RATMAN_FANG, -1);
						takeItems(player, LANG_KLIZARDMAN_TOOTH, -1);
						takeItems(player, FELIM_LIZARDMAN_TOOTH, -1);
						takeItems(player, LEATHER_POUCH_4, -1);
						giveItems(player, LEATHER_POUCH_FULL_4, 1);
					}
					else
					{
						playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
				}
				break;
			}
			case VUKU_ORC_FIGHTER:
			{
				if (st.isCond(11))
				{
					if (getQuestItemsCount(player, VUKU_ORC_TUSK) < 3)
					{
						giveItems(player, VUKU_ORC_TUSK, 1);
					}
					
					if ((getQuestItemsCount(player, VUKU_ORC_TUSK) >= 3) && (getQuestItemsCount(player, RATMAN_FANG) >= 3) && (getQuestItemsCount(player, LANG_KLIZARDMAN_TOOTH) >= 3) && (getQuestItemsCount(player, FELIM_LIZARDMAN_TOOTH) >= 3))
					{
						st.setCond(12, true);
						takeItems(player, VUKU_ORC_TUSK, -1);
						takeItems(player, RATMAN_FANG, -1);
						takeItems(player, LANG_KLIZARDMAN_TOOTH, -1);
						takeItems(player, FELIM_LIZARDMAN_TOOTH, -1);
						takeItems(player, LEATHER_POUCH_4, -1);
						giveItems(player, LEATHER_POUCH_FULL_4, 1);
					}
					else
					{
						playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
				}
				break;
			}
			case LANGK_LIZARDMAN_WARRIOR:
			{
				if (st.isCond(11))
				{
					if (getQuestItemsCount(player, LANG_KLIZARDMAN_TOOTH) < 3)
					{
						giveItems(player, LANG_KLIZARDMAN_TOOTH, 1);
					}
					
					if ((getQuestItemsCount(player, LANG_KLIZARDMAN_TOOTH) >= 3) && (getQuestItemsCount(player, RATMAN_FANG) >= 3) && (getQuestItemsCount(player, FELIM_LIZARDMAN_TOOTH) >= 3) && (getQuestItemsCount(player, VUKU_ORC_TUSK) >= 3))
					{
						st.setCond(12, true);
						takeItems(player, VUKU_ORC_TUSK, -1);
						takeItems(player, RATMAN_FANG, -1);
						takeItems(player, LANG_KLIZARDMAN_TOOTH, -1);
						takeItems(player, FELIM_LIZARDMAN_TOOTH, -1);
						takeItems(player, LEATHER_POUCH_4, -1);
						giveItems(player, LEATHER_POUCH_FULL_4, 1);
					}
					else
					{
						playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
				}
				break;
			}
			case RATMAN_WARRIOR:
			{
				if (st.isCond(11))
				{
					if (getQuestItemsCount(player, RATMAN_FANG) < 3)
					{
						giveItems(player, RATMAN_FANG, 1);
					}
					
					if ((getQuestItemsCount(player, RATMAN_FANG) >= 3) && (getQuestItemsCount(player, LANG_KLIZARDMAN_TOOTH) >= 3) && (getQuestItemsCount(player, FELIM_LIZARDMAN_TOOTH) >= 3) && (getQuestItemsCount(player, VUKU_ORC_TUSK) >= 3))
					{
						st.setCond(12, true);
						takeItems(player, VUKU_ORC_TUSK, -1);
						takeItems(player, RATMAN_FANG, -1);
						takeItems(player, LANG_KLIZARDMAN_TOOTH, -1);
						takeItems(player, FELIM_LIZARDMAN_TOOTH, -1);
						takeItems(player, LEATHER_POUCH_4, -1);
						giveItems(player, LEATHER_POUCH_FULL_4, 1);
					}
					else
					{
						playSound(player, QuestSound.ITEMSOUND_QUEST_ITEMGET);
					}
				}
				break;
			}
		}
	}
	
	private static boolean checkWeapon(Player player)
	{
		final Weapon weapon = player.getActiveWeaponItem();
		if (weapon == null)
		{
			return true;
		}
		
		final WeaponType type = weapon.getItemType();
		return (type == WeaponType.FIST) || (type == WeaponType.DUALFIST);
	}
}
