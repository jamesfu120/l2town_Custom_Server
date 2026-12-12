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
package quests.Q10301_ShadowOfTerrorBlackishRedFog;

import java.util.Collection;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.instance.Item;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLevelChanged;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerPressTutorialMark;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowHtml;
import org.l2jmobius.gameserver.network.serverpackets.TutorialShowQuestionMark;

/**
 * Shadow of Terror: Blackish Red Fog (10301)
 * @author St3eT, Gigi, Mobius
 */
public class Q10301_ShadowOfTerrorBlackishRedFog extends Quest
{
	// NPCs
	private static final int LADA = 33100;
	private static final int SLASKI = 32893;
	private static final int LARGE_VERDANT_WILDS = 33489;
	private static final int WHISP = 27456;
	
	// Items
	private static final int LADA_LETTER = 17725; // Lada's Letter
	private static final int GLIMMER_CRYSTAL = 17604; // Glimmer Crystal
	private static final int SPIRIT_ITEM = 17588; // Calsuled Whisp
	private static final int FAIRY = 17380; // Agathion - Fairy
	
	// Skills
	private static final int WHISP_SKILL = 12001;
	
	// Misc
	private static final int MIN_LEVEL = 88;
	
	public Q10301_ShadowOfTerrorBlackishRedFog()
	{
		super(10301);
		addItemTalkId(LADA_LETTER);
		addTalkId(LADA, SLASKI);
		addSkillSeeId(LARGE_VERDANT_WILDS);
		addAttackId(WHISP);
		addCondMinLevel(MIN_LEVEL, "33100-08.htm");
		registerQuestItems(SPIRIT_ITEM, GLIMMER_CRYSTAL);
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		String htmltext = null;
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return htmltext;
		}
		
		switch (event)
		{
			case "33100-02.htm":
			case "33100-03.htm":
			case "32893-02.html":
			case "32893-03.html":
			case "32893-04.html":
			case "32893-05.html":
			{
				htmltext = event;
				break;
			}
			case "33100-04.htm":
			{
				if (!qs.isCond(1))
				{
					break;
				}
				
				qs.setCond(2, true);
				htmltext = event;
				giveItems(player, GLIMMER_CRYSTAL, 10);
				break;
			}
			case "giveCrystals":
			{
				if (!qs.isStarted())
				{
					break;
				}
				
				if (getQuestItemsCount(player, GLIMMER_CRYSTAL) < 1)
				{
					giveItems(player, GLIMMER_CRYSTAL, 5);
					htmltext = "33100-06.html";
					break;
				}
				
				htmltext = "33100-06a.html";
				break;
			}
			default:
			{
				if (event.startsWith("giveReward_") && qs.isCond(3) && (player.getLevel() >= MIN_LEVEL) && (getQuestItemsCount(player, SPIRIT_ITEM) >= 1))
				{
					final int itemId = Integer.parseInt(event.replace("giveReward_", ""));
					qs.exitQuest(false, true);
					giveAdena(player, 1_863_420, false);
					giveItems(player, itemId, 15);
					giveItems(player, FAIRY, 1);
					addExpAndSp(player, 26_920_620, 6_460);
					htmltext = "32893-06.html";
				}
			}
		}
		
		return htmltext;
	}
	
	@Override
	public String onItemTalk(Item item, Player player)
	{
		String htmltext = getNoQuestMsg(player);
		final QuestState qs = getQuestState(player, true);
		boolean startQuest = false;
		switch (qs.getState())
		{
			case State.CREATED:
			{
				startQuest = true;
				break;
			}
		}
		
		if (startQuest)
		{
			if (player.getLevel() >= MIN_LEVEL)
			{
				qs.startQuest();
				takeItems(player, LADA_LETTER, -1);
				htmltext = "start.htm";
			}
			else
			{
				htmltext = "33100-08.htm";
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
			case State.STARTED:
			{
				if (npc.getId() == LADA)
				{
					if (qs.isCond(1))
					{
						htmltext = "33100-01.htm";
					}
					else if (qs.isCond(2))
					{
						htmltext = "33100-05.html";
					}
					else if (qs.isCond(3))
					{
						htmltext = "33100-07.html";
					}
				}
				else if (npc.getId() == SLASKI)
				{
					if (qs.isCond(3))
					{
						htmltext = "32893-01.html";
					}
				}
				break;
			}
			case State.COMPLETED:
			{
				if (npc.getId() == SLASKI)
				{
					htmltext = "32893-07.html";
				}
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onSkillSee(Npc npc, Player caster, Skill skill, Collection<WorldObject> targets, boolean isSummon)
	{
		final QuestState qs = getQuestState(caster, false);
		if ((qs != null) && qs.isCond(2) && (skill.getId() == WHISP_SKILL))
		{
			for (int i1 = 0; i1 < 3; i1++)
			{
				final Npc whisp = addSpawn(WHISP, caster.getX() + getRandom(-20, 20), caster.getY() + getRandom(-20, 20), caster.getZ(), 0, true, 30000, false);
				whisp.setTitle(caster.getName());
				whisp.broadcastInfo();
			}
		}
	}
	
	@Override
	public void onAttack(Npc npc, Player attacker, int damage, boolean isSummon)
	{
		final QuestState qs = getQuestState(attacker, false);
		if ((qs != null) && qs.isCond(2) && (getRandom(1000) < 300))
		{
			showOnScreenMsg(attacker, NpcStringId.YOU_VE_CAPTURED_A_WISP_SUCCESSFULLY, ExShowScreenMessage.TOP_CENTER, 10000);
			giveItems(attacker, SPIRIT_ITEM, 1);
			takeItems(attacker, GLIMMER_CRYSTAL, -1);
			qs.setCond(1);
			qs.setCond(3, true);
		}
	}
	
	@RegisterEvent(EventType.ON_PLAYER_LEVEL_CHANGED)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLevelChanged(OnPlayerLevelChanged event)
	{
		if (PlayerConfig.DISABLE_TUTORIAL)
		{
			return;
		}
		
		final Player player = event.getPlayer();
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) && (event.getOldLevel() < event.getNewLevel()) && canStartQuest(player))
		{
			player.sendPacket(new TutorialShowQuestionMark(getId(), 1));
			playSound(player, QuestSound.ITEMSOUND_QUEST_TUTORIAL);
		}
	}
	
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		if (PlayerConfig.DISABLE_TUTORIAL)
		{
			return;
		}
		
		final Player player = event.getPlayer();
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) && canStartQuest(player) && !hasQuestItems(player, LADA_LETTER))
		{
			player.sendPacket(new TutorialShowQuestionMark(getId(), 1));
			playSound(player, QuestSound.ITEMSOUND_QUEST_TUTORIAL);
		}
	}
	
	@RegisterEvent(EventType.ON_PLAYER_PRESS_TUTORIAL_MARK)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerPressTutorialMark(OnPlayerPressTutorialMark event)
	{
		final Player player = event.getPlayer();
		if ((event.getMarkId() == getId()) && canStartQuest(player))
		{
			final String html = getHtm(player, "popup.html");
			player.sendPacket(new TutorialShowHtml(html));
			if (!hasQuestItems(player, LADA_LETTER))
			{
				giveItems(player, LADA_LETTER, 1);
			}
		}
	}
}
