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
package quests.Q10431_TheSealOfPunishmentDenOfEvil;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.util.LocationUtil;

/**
 * The Seal of Punishment: Den of Evil (10431)
 * @author Stayway, Trevor The Third, Mobius
 */
public class Q10431_TheSealOfPunishmentDenOfEvil extends Quest
{
	// NPCs
	private static final int JOKEL = 33868;
	private static final int CHAIREN = 32655;
	private static final int RAGNA_ORC_WARRIOR = 22692;
	private static final int RAGNA_ORC_HERO = 22693;
	private static final int RAGNA_ORC_COMMANDER = 22694;
	private static final int RAGNA_ORC_HEALER = 22695;
	private static final int RAGNA_ORC_SHAMAN = 22696;
	private static final int RANGA_ORC_PRIEST = 22697;
	private static final int RAGNA_ORC_ARCHER = 22698;
	private static final int RAGNA_ORC_SNIPER = 22699;
	private static final int VARANGKAS_DRE_VANUL = 22701;
	private static final int VARANGKAS_DESTROYER = 22702;
	private static final int[] MONSTERS =
	{
		RAGNA_ORC_WARRIOR,
		RAGNA_ORC_HERO,
		RAGNA_ORC_COMMANDER,
		RAGNA_ORC_HEALER,
		RAGNA_ORC_SHAMAN,
		RANGA_ORC_PRIEST,
		RAGNA_ORC_ARCHER,
		RAGNA_ORC_SNIPER,
		VARANGKAS_DRE_VANUL,
		VARANGKAS_DESTROYER,
	};
	
	// Items
	private static final int EVIL_FREED_SOUL = 36715;
	private static final int STEEL_DOOR_GUILD_COINS = 37045;
	
	// Misc
	private static final int MIN_LEVEL = 81;
	private static final int MAX_LEVEL = 84;
	private static final Set<Integer> TRACKING_EVIL_CATEGORY = new HashSet<>();
	static
	{
		TRACKING_EVIL_CATEGORY.add(PlayerClass.DUELIST.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.PHOENIX_KNIGHT.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.HELL_KNIGHT.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.ADVENTURER.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.EVA_TEMPLAR.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.SWORD_MUSE.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.WIND_RIDER.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.SHILLIEN_TEMPLAR.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.SPECTRAL_DANCER.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.GHOST_HUNTER.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.GRAND_KHAVATARI.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.DOOMBRINGER.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.MALE_SOUL_HOUND.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.FEMALE_SOUL_HOUND.getId());
		TRACKING_EVIL_CATEGORY.add(PlayerClass.JUDICATOR.getId());
	}
	
	// Rewards
	private static final int EXP_REWARD = 28240800;
	private static final int SP_REWARD = 6777;
	private static final int GUILD_COINS_REWARD = 60;
	
	public Q10431_TheSealOfPunishmentDenOfEvil()
	{
		super(10431);
		addStartNpc(JOKEL);
		addTalkId(JOKEL, CHAIREN);
		addKillId(MONSTERS);
		addCondLevel(MIN_LEVEL, MAX_LEVEL, "conditions.htm");
		addCondStart(p -> TRACKING_EVIL_CATEGORY.contains(p.getPlayerClass().getId()), "conditions.htm");
		registerQuestItems(EVIL_FREED_SOUL);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return getNoQuestMsg(player);
		}
		
		String htmltext = event;
		switch (event)
		{
			case "32655-02.htm":
			case "33868-02.htm":
			case "33868-03.htm":
			{
				htmltext = event;
				break;
			}
			case "33868-04.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				qs.setCond(2); // arrow hack
				qs.setCond(1);
				htmltext = event;
				break;
			}
			case "32655-03.html":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(2, true);
				htmltext = event;
				break;
			}
			case "32655-06.html":
			{
				if (!qs.isCond(3))
				{
					break;
				}
				
				giveItems(player, STEEL_DOOR_GUILD_COINS, GUILD_COINS_REWARD);
				addExpAndSp(player, EXP_REWARD, SP_REWARD);
				qs.exitQuest(false, true);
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
		switch (qs.getState())
		{
			case State.CREATED:
			{
				if (npc.getId() == JOKEL)
				{
					htmltext = "33868-01.htm";
				}
				break;
			}
			case State.STARTED:
			{
				if ((npc.getId() == JOKEL) && (qs.isCond(1)))
				{
					htmltext = "33868-05.html";
				}
				else if (npc.getId() == CHAIREN)
				{
					switch (qs.getCond())
					{
						case 1:
						{
							htmltext = "32655-01.html";
							break;
						}
						case 2:
						{
							htmltext = "32655-04.html";
							break;
						}
						case 3:
						{
							htmltext = "32655-05.html";
							break;
						}
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				htmltext = getAlreadyCompletedMsg(player);
				break;
			}
		}
		
		return htmltext;
	}
	
	private void giveItem(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(2))
		{
			if (giveItemRandomly(player, EVIL_FREED_SOUL, 1, 50, 1, true))
			{
				qs.setCond(3, true);
			}
		}
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (killer.isInParty())
		{
			for (Player member : killer.getParty().getMembers())
			{
				if (LocationUtil.checkIfInRange(1500, npc, member, false))
				{
					giveItem(npc, member);
				}
			}
		}
		else
		{
			giveItem(npc, killer);
		}
	}
}
