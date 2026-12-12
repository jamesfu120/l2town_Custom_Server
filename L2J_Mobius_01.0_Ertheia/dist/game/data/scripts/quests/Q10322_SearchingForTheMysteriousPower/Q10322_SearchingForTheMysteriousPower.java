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
package quests.Q10322_SearchingForTheMysteriousPower;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.enums.ChatType;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowHtml;
import org.l2jmobius.gameserver.util.LocationUtil;

import quests.Q10321_QualificationsOfTheSeeker.Q10321_QualificationsOfTheSeeker;

/**
 * Searching For The Mysterious Power (10322)
 * @author ivantotov, Gladicek, Trevor The Third
 */
public class Q10322_SearchingForTheMysteriousPower extends Quest
{
	// NPCs
	private static final int SHANNON = 32974;
	private static final int ADVENTURERS_GUIDE = 32981;
	private static final int EVAIN = 33464;
	
	// Monster
	private static final int SCARECROW = 27457;
	
	// Items
	private static final int APPRENTICE_ADVENTURERS_STAFF = 7816;
	private static final int APPRENTICE_ADVENTURERS_BONE_CLUB = 7817;
	private static final int APPRENTICE_ADVENTURERS_KNIFE = 7818;
	private static final int APPRENTICE_ADVENTURERS_CESTUS = 7819;
	private static final int APPRENTICE_ADVENTURERS_BOW = 7820;
	private static final int APPRENTICE_ADVENTURERS_LONG_SWORD = 7821;
	private static final int HEALING_POTION = 1060;
	private static final int WOODEN_ARROW = 17;
	
	// Misc
	private static final int MAX_LEVEL = 20;
	
	// Rewards
	private static final int EXP_REWARD = 300;
	private static final int SP_REWARD = 5;
	private static final int ADENA_REWARD = 7000;
	private static final int ADVENTURERS_WEAPON_REWARD = 1;
	private static final int HEALING_POTION_REWARD = 50;
	private static final int WOODEN_ARROW_REWARD = 500;
	
	// Buffs
	private static final SkillHolder[] FIGHTER_BUFFS =
	{
		new SkillHolder(4322, 1), // Wind Walk
		new SkillHolder(4323, 1), // Shield
		new SkillHolder(5637, 1), // Magic Barrier
		new SkillHolder(4324, 1), // Bless the Body
		new SkillHolder(4325, 1), // Vampiric Rage
		new SkillHolder(4326, 1), // Regeneration
	};
	private static final SkillHolder[] MAGE_BUFFS =
	{
		new SkillHolder(4322, 1), // Wind Walk
		new SkillHolder(4323, 1), // Shield
		new SkillHolder(5637, 1), // Magic Barrier
		new SkillHolder(4328, 1), // Bless the Soul
		new SkillHolder(4329, 1), // Acumen
		new SkillHolder(4330, 1), // Concentration
		new SkillHolder(4331, 1), // Empower
	};
	
	public Q10322_SearchingForTheMysteriousPower()
	{
		super(10322);
		addStartNpc(SHANNON);
		addTalkId(SHANNON, ADVENTURERS_GUIDE, EVAIN);
		addKillId(SCARECROW);
		addCondMaxLevel(MAX_LEVEL, "32974-01a.html");
		addCondCompletedQuest(Q10321_QualificationsOfTheSeeker.class.getSimpleName(), "32974-01a.html");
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
			case "32974-03.html":
			{
				if (!qs.isCreated())
				{
					break;
				}
				
				qs.startQuest();
				qs.setCond(2); // arrow hack
				qs.setCond(1);
				htmltext = event;
				break;
			}
			case "32974-02.htm":
			{
				htmltext = event;
				break;
			}
			case "32981-02.html":
			{
				if (qs.isCond(4))
				{
					final SkillHolder[] buffs = player.isMageClass() ? MAGE_BUFFS : FIGHTER_BUFFS;
					if (buffs != null)
					{
						npc.setTarget(player);
						for (SkillHolder holder : buffs)
						{
							holder.getSkill().applyEffects(npc, player);
						}
					}
					
					player.sendPacket(new TutorialShowHtml(npc.getObjectId(), "..\\L2Text\\QT_002_Guide_01.htm", TutorialShowHtml.LARGE_WINDOW));
					qs.setCond(5, true);
					htmltext = event;
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		final QuestState qs = getQuestState(killer, false);
		if ((qs != null) && qs.isStarted() && LocationUtil.checkIfInRange(1500, npc, killer, true))
		{
			if (qs.isCond(2))
			{
				qs.setCond(3, true);
			}
			else if (qs.isCond(5))
			{
				qs.setCond(6, true);
			}
		}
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
				if (npc.getId() == SHANNON)
				{
					htmltext = "32974-01.htm";
					break;
				}
				else if (npc.getId() == EVAIN)
				{
					htmltext = "33464-07.html";
					break;
				}
				else if (npc.getId() == ADVENTURERS_GUIDE)
				{
					htmltext = "32981-04.html";
					break;
				}
			}
			case State.STARTED:
			{
				if (npc.getId() == SHANNON)
				{
					if (qs.isCond(1))
					{
						htmltext = "32974-04.html";
						break;
					}
				}
				else if (npc.getId() == ADVENTURERS_GUIDE)
				{
					if (qs.isCond(4))
					{
						htmltext = "32981-01.html";
						break;
					}
					else if (qs.isCond(5))
					{
						htmltext = "32981-03.html";
						break;
					}
				}
				else if (npc.getId() == EVAIN)
				{
					switch (qs.getCond())
					{
						case 1:
						{
							qs.setCond(2, true);
							htmltext = "33464-01.html";
							break;
						}
						case 2:
						{
							htmltext = "33464-02.html";
							break;
						}
						case 3:
						{
							qs.setCond(4, true);
							htmltext = "33464-03.html";
							break;
						}
						case 4:
						{
							htmltext = "33464-04.html";
							break;
						}
						case 5:
						{
							htmltext = "33464-05.html";
							break;
						}
						case 6:
						{
							showOnScreenMsg(player, NpcStringId.WEAPONS_HAVE_BEEN_ADDED_TO_YOUR_INVENTORY, ExShowScreenMessage.TOP_CENTER, 4500);
							giveAdena(player, ADENA_REWARD, true);
							addExpAndSp(player, EXP_REWARD, SP_REWARD);
							giveItems(player, WOODEN_ARROW, WOODEN_ARROW_REWARD);
							giveItems(player, HEALING_POTION, HEALING_POTION_REWARD);
							giveItems(player, APPRENTICE_ADVENTURERS_STAFF, ADVENTURERS_WEAPON_REWARD);
							giveItems(player, APPRENTICE_ADVENTURERS_BONE_CLUB, ADVENTURERS_WEAPON_REWARD);
							giveItems(player, APPRENTICE_ADVENTURERS_KNIFE, ADVENTURERS_WEAPON_REWARD);
							giveItems(player, APPRENTICE_ADVENTURERS_CESTUS, ADVENTURERS_WEAPON_REWARD);
							giveItems(player, APPRENTICE_ADVENTURERS_BOW, ADVENTURERS_WEAPON_REWARD);
							giveItems(player, APPRENTICE_ADVENTURERS_LONG_SWORD, ADVENTURERS_WEAPON_REWARD);
							npc.broadcastSay(ChatType.NPC_GENERAL, NpcStringId.THERE_S_THE_NEXT_TRAINING_STEP);
							qs.exitQuest(false, true);
							htmltext = "33464-06.html";
							break;
						}
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if (npc.getId() == SHANNON)
				{
					htmltext = "32974-05.html";
					break;
				}
				else if (npc.getId() == EVAIN)
				{
					htmltext = "33464-08.html";
					break;
				}
				// Official is using same html for created/completed
				else if (npc.getId() == ADVENTURERS_GUIDE)
				{
					htmltext = "32981-04.html";
					break;
				}
			}
		}
		
		return htmltext;
	}
}
