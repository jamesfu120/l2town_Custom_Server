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
package quests.Q10867_GoneMissing;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

/**
 * Gone Missing (10867)<br>
 * Pile of Bones 1-4 (34024-34027) have no stats template and no spawn anywhere in this branch's own data/ (data/stats/npcs/34000-34099.xml has no id="34024".."34027"; Classic_2.9_SecretOfEmpire, Classic_2.9.5_Saviors and Classic_2.7_Antharas each carry one under the same four ids, but every one of theirs is tagged "AUTO GENERATED NPC TODO: FIX IT" with str/int/dex/hp/mp values that disagree between those three branches, so none of them is a citable source for this branch. A genuine spawn-coordinate source for these four does exist (D:/Users/ivana/Downloads/AyudaMobius/ _x/soe/script/npcpos.txt lines 19637-19640, byte-identical in the Tales Untold and The Kamael packs' own npcpos.txt), but applying it needs a stats template that has no sourced value in this branch, so it stays undone here; see datapack/06_Q10867_GoneMissing_pileOfBones_no_spawn.txt.
 * @author Altur
 */
public class Q10867_GoneMissing extends Quest
{
	// NPCs
	private static final int NIKIA = 34020;
	private static final int PIRATE_GHOST_1 = 34022;
	private static final int PIRATE_GHOST_2 = 34023;
	private static final int PILE_OF_BONES_1 = 34024; // Gives Spiteful Soul Skull.
	private static final int PILE_OF_BONES_2 = 34025; // Gives Spiteful Soul Rib Bone.
	private static final int PILE_OF_BONES_3 = 34026; // Gives Spiteful Soul Arm Bone.
	private static final int PILE_OF_BONES_4 = 34027; // Gives Spiteful Soul Thigh Bone.
	
	// Items
	private static final int SPITEFUL_SOUL_SKULL = 90734;
	private static final int SPITEFUL_SOUL_RIB_BONE = 90735;
	private static final int SPITEFUL_SOUL_ARM_BONE = 90736;
	private static final int SPITEFUL_SOUL_THIGH_BONE = 90737;
	
	// Skill
	private static final int PIRATE_COSTUME = 50001; // Transform: Pirate Costume.
	
	// Misc
	private static final int MIN_LEVEL = 70;
	private static final long EXP_REWARD = 300000;
	private static final int SP_REWARD = 9000;
	private static final long ADENA_REWARD = 30000;
	
	// Prerequisite quest: the retail block gates the start on GetOneTimeQuestFlag(talker, @occupy_the_devils_isle) == 1.
	private static final String PREREQUISITE_QUEST = "Q10866_PunitiveOperationOnTheDevilIsle";
	
	public Q10867_GoneMissing()
	{
		super(10867);
		addStartNpc(NIKIA);
		addTalkId(NIKIA, PIRATE_GHOST_1, PIRATE_GHOST_2 /* , PILE_OF_BONES_1 */ /* , PILE_OF_BONES_2 */ /* , PILE_OF_BONES_3 */ /* , PILE_OF_BONES_4 */);
		registerQuestItems(SPITEFUL_SOUL_SKULL, SPITEFUL_SOUL_RIB_BONE, SPITEFUL_SOUL_ARM_BONE, SPITEFUL_SOUL_THIGH_BONE);
		setQuestNameNpcStringId(NpcStringId.LV_70_GONE_MISSING);
	}
	
	private static boolean isPrerequisiteCompleted(Player player)
	{
		final QuestState prereq = player.getQuestState(PREREQUISITE_QUEST);
		return (prereq != null) && prereq.isCompleted();
	}
	
	private static int getRemainsItemId(int npcId)
	{
		switch (npcId)
		{
			case PILE_OF_BONES_1:
			{
				return SPITEFUL_SOUL_SKULL;
			}
			case PILE_OF_BONES_2:
			{
				return SPITEFUL_SOUL_RIB_BONE;
			}
			case PILE_OF_BONES_3:
			{
				return SPITEFUL_SOUL_ARM_BONE;
			}
			case PILE_OF_BONES_4:
			{
				return SPITEFUL_SOUL_THIGH_BONE;
			}
			default:
			{
				return 0;
			}
		}
	}
	
	private static String getRemainsHtmlPrefix(int npcId)
	{
		switch (npcId)
		{
			case PILE_OF_BONES_1:
			{
				return "pile_of_bones1_q10867_";
			}
			case PILE_OF_BONES_2:
			{
				return "pile_of_bones2_q10867_";
			}
			case PILE_OF_BONES_3:
			{
				return "pile_of_bones3_q10867_";
			}
			case PILE_OF_BONES_4:
			{
				return "pile_of_bones4_q10867_";
			}
			default:
			{
				return null;
			}
		}
	}
	
	private static boolean hasAllRemains(Player player)
	{
		return (getQuestItemsCount(player, SPITEFUL_SOUL_SKULL) > 0) && (getQuestItemsCount(player, SPITEFUL_SOUL_RIB_BONE) > 0) && (getQuestItemsCount(player, SPITEFUL_SOUL_ARM_BONE) > 0) && (getQuestItemsCount(player, SPITEFUL_SOUL_THIGH_BONE) > 0);
	}
	
	private static void castPirateCostume(Player player)
	{
		SkillData.getInstance().getSkill(PIRATE_COSTUME, 1).activateSkill(player, player);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		final int npcId = npc.getId();
		String htmltext = null;
		switch (npcId)
		{
			case NIKIA:
			{
				switch (event)
				{
					case "reply_1":
					{
						if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !isPrerequisiteCompleted(player))
						{
							break;
						}
						
						htmltext = "investgator_nikia_q10867_03.htm";
						break;
					}
					case "reply_2":
					{
						if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !isPrerequisiteCompleted(player))
						{
							break;
						}
						
						htmltext = "investgator_nikia_q10867_04.htm";
						break;
					}
					case "quest_accept":
					{
						if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL) || !isPrerequisiteCompleted(player))
						{
							break;
						}
						
						qs.startQuest();
						htmltext = "investgator_nikia_q10867_05.htm";
						break;
					}
					case "reply_3":
					{
						if (!qs.isCond(2))
						{
							break;
						}
						
						htmltext = "investgator_nikia_q10867_08.htm";
						break;
					}
					case "reply_4":
					{
						if (!qs.isCond(2))
						{
							break;
						}
						
						htmltext = "investgator_nikia_q10867_09.htm";
						break;
					}
					case "reply_5":
					{
						if (!qs.isCond(2))
						{
							break;
						}
						
						htmltext = "investgator_nikia_q10867_10.htm";
						break;
					}
					case "reply_6":
					{
						if (!qs.isCond(2))
						{
							break;
						}
						
						if (player.isTransformed())
						{
							htmltext = "investgator_nikia_q10867_13.htm";
						}
						else if (player.hasSummon())
						{
							htmltext = "investgator_nikia_q10867_15.htm";
						}
						else
						{
							castPirateCostume(player);
							qs.setCond(3, true);
							htmltext = "investgator_nikia_q10867_11.htm";
						}
						break;
					}
					case "reply_7":
					{
						if (player.hasSummon())
						{
							htmltext = "investgator_nikia_q10867_15.htm";
						}
						else if (qs.isCond(3))
						{
							if (player.isTransformed())
							{
								htmltext = "investgator_nikia_q10867_13.htm";
							}
							else
							{
								castPirateCostume(player);
								htmltext = "investgator_nikia_q10867_14.htm";
							}
						}
						break;
					}
					default:
					{
						break;
					}
				}
				break;
			}
			case PIRATE_GHOST_1:
			case PIRATE_GHOST_2:
			{
				final String prefix = (npcId == PIRATE_GHOST_1) ? "pirate_ghost1_q10867_" : "pirate_ghost2_q10867_";
				switch (event)
				{
					case "reply_1":
					{
						if (!qs.isCond(1))
						{
							break;
						}
						
						htmltext = prefix + "02.htm";
						break;
					}
					case "reply_2":
					{
						if (!qs.isCond(1))
						{
							break;
						}
						
						htmltext = prefix + "03.htm";
						break;
					}
					case "reply_3":
					{
						if (!qs.isCond(1))
						{
							break;
						}
						
						qs.setCond(2, true);
						htmltext = prefix + "04.htm";
						break;
					}
					case "reply_10":
					{
						if (!qs.isCond(4) || (player.getLevel() < MIN_LEVEL))
						{
							break;
						}
						
						takeItems(player, SPITEFUL_SOUL_SKULL, -1);
						takeItems(player, SPITEFUL_SOUL_RIB_BONE, -1);
						takeItems(player, SPITEFUL_SOUL_ARM_BONE, -1);
						takeItems(player, SPITEFUL_SOUL_THIGH_BONE, -1);
						addExpAndSp(player, EXP_REWARD, SP_REWARD);
						giveAdena(player, ADENA_REWARD, true);
						qs.exitQuest(QuestFinishType.ONE_TIME, true);
						htmltext = prefix + "08.htm";
						break;
					}
					default:
					{
						break;
					}
				}
				break;
			}
			case PILE_OF_BONES_1:
			case PILE_OF_BONES_2:
			case PILE_OF_BONES_3:
			case PILE_OF_BONES_4:
			{
				if (event.equals("reply_1"))
				{
					if (!qs.isCond(3))
					{
						break;
					}
					
					final int itemId = getRemainsItemId(npcId);
					if (getQuestItemsCount(player, itemId) > 0)
					{
						break;
					}
					
					giveItems(player, itemId, 1);
					final String prefix = getRemainsHtmlPrefix(npcId);
					if (hasAllRemains(player))
					{
						qs.setCond(4, true);
						htmltext = prefix + "03.htm";
					}
					else
					{
						htmltext = prefix + "02.htm";
					}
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
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		final int npcId = npc.getId();
		String htmltext = getNoQuestMsg(player);
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npcId == NIKIA)
				{
					htmltext = ((player.getLevel() >= MIN_LEVEL) && isPrerequisiteCompleted(player)) ? "investgator_nikia_q10867_01.htm" : "investgator_nikia_q10867_02.htm";
				}
				break;
			}
			case State.STARTED:
			{
				switch (npcId)
				{
					case NIKIA:
					{
						if (qs.isCond(1))
						{
							htmltext = "investgator_nikia_q10867_06.htm";
						}
						else if (qs.isCond(2))
						{
							htmltext = "investgator_nikia_q10867_07.htm";
						}
						else if (qs.isCond(3))
						{
							htmltext = "investgator_nikia_q10867_12.htm";
						}
						break;
					}
					case PIRATE_GHOST_1:
					case PIRATE_GHOST_2:
					{
						final String prefix = (npcId == PIRATE_GHOST_1) ? "pirate_ghost1_q10867_" : "pirate_ghost2_q10867_";
						if (qs.isCond(1))
						{
							htmltext = prefix + "01.htm";
						}
						else if (qs.isCond(2))
						{
							htmltext = prefix + "05.htm";
						}
						else if (qs.isCond(3))
						{
							htmltext = player.isTransformed() ? (prefix + "09.htm") : (prefix + "06.htm");
						}
						else if (qs.isCond(4))
						{
							htmltext = player.isTransformed() ? (prefix + "09.htm") : (prefix + "07.htm");
						}
						break;
					}
					case PILE_OF_BONES_1:
					case PILE_OF_BONES_2:
					case PILE_OF_BONES_3:
					case PILE_OF_BONES_4:
					{
						if (qs.isCond(3) || qs.isCond(4))
						{
							final int itemId = getRemainsItemId(npcId);
							final String prefix = getRemainsHtmlPrefix(npcId);
							htmltext = (getQuestItemsCount(player, itemId) == 0) ? (prefix + "01.htm") : (prefix + "04.htm");
						}
						break;
					}
					default:
					{
						break;
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if (npcId == NIKIA)
				{
					htmltext = getAlreadyCompletedMsg(player, QuestFinishType.ONE_TIME);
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
}
