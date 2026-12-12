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
package quests.Q10506_DianasRequest;

import java.util.HashSet;
import java.util.Set;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.NpcLogListHolder;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.network.NpcStringId;

/**
 * Diana's Request (10506)<br>
 * This branch's own client dump carries zero journal rows for id 10506 (no "id=10506" line anywhere in questdata_clients/L2J_Mobius_Classic_2.5_Zaken.txt), unlike the level-80, three-different-monster revision of this same id already ported to 03.0_Helios and 05.0_Salvation from their own client rows. For this branch the only usable source is the soe/questdata.txt block (level 25, monsters mist_terror / poison_predator / monstereye_searcher) -- the same block that was ruled the wrong era for Helios/Salvation. Every id below is cross-checked against this branch's own data/stats, not against the block's raw pack-id conversion: DIANA 9001 replaces the block's ev_missmr_diana -> 8625 (the HighFive-era id, absent from this branch); stats/npcs/09000-09099.xml:22 names 9001 "Diana" / "Contest Participant", the same title used on 8625 in Helios/Salvation. MIST_TERROR 20371 and MONSTER_EYE_SEARCHER 20265 match this branch's own npc names verbatim. The block's poison_predator resolves to 20050, which exists in this branch as "Poisonous Thornleg", not "Poison Predator" -- kept, same divergence pattern as Helios's Spiked Stakato Sorcerer/Wizard. Per-stage drop chances (500/1000 earring, 750/1000 ring, 1000/1000 necklace) are the block's own RandOrPreset(1000) rolls, kept as-is because for this branch the block is not a discarded, wrong-era source, it is the only one available. Items 27531-27534 do not exist in this branch (no data/stats/items/27500-27599.xml); added via datapack/08_stats_items_27500-27599.new_file.xml, copied verbatim from 03.0_Helios's stock definitions. DIANA has no spawn anywhere in this branch's data/spawns/ tree, the same undocumented gap already open on 03.0_Helios's NPC 8625; left open here too, no coordinate source found (npcpos.txt has no "diana" entry either). HTML WORDING DISCLOSURE: no Korean client text exists anywhere in this project's material for the level-25 revision (this branch's own client dump is empty for id 10506, see above, and the soe block carries only handler code, no dialogue strings). work/retail/10506/ is the only Korean text found for this quest id, sourced from the Prelude of War pack (27-03-2019), which is the level-80 Demon Knight / Homunculus / Spiked Stakato Wizard revision -- the same revision already ruled the wrong era for this branch above. The ten pages here follow that text's narrative beats, tone and structure (Diana's framing story, the three-item loss, the closing "special gift" line) translated to English, with every concrete fact replaced by this branch's own level-25 data: monster names (Mist Terror / Poisonous Thornleg / Monster Eye Searcher) from the block above, and their hunting grounds (Oren, Gludio's Ruins of Despair, Dion Hills) read off this branch's own data/spawns/{Oren,Gludio,Dion}/*.xml, both zone names attested elsewhere in this branch's own data/html and data/stats strings. No line is a literal translation of the Prelude of War text; treat the wording as adapted-in-style, not as a sourced quote, pending a genuine level-25 Korean source if one turns up later.
 * @author Altur
 */
public class Q10506_DianasRequest extends Quest
{
	// NPC
	private static final int DIANA = 9001;
	
	// Monsters
	private static final int MIST_TERROR = 20371;
	private static final int POISONOUS_THORNLEG = 20050; // soe block symbol poison_predator
	private static final int MONSTER_EYE_SEARCHER = 20265;
	
	// Items
	private static final int EARRING_OF_DIANA = 27531;
	private static final int RING_OF_DIANA = 27532;
	private static final int NECKLACE_OF_DIANA = 27533;
	private static final int DIANAS_RECOMMENDATION = 27534;
	
	// Misc
	private static final int MIN_LEVEL = 25;
	private static final int EARRING_CHANCE = 500;
	private static final int RING_CHANCE = 750;
	
	public Q10506_DianasRequest()
	{
		super(10506);
		addStartNpc(DIANA);
		addTalkId(DIANA);
		addKillId(MIST_TERROR, POISONOUS_THORNLEG, MONSTER_EYE_SEARCHER);
		addCondMinLevel(MIN_LEVEL, "ev_missmr_diana_q10506_02.htm");
		registerQuestItems(EARRING_OF_DIANA, RING_OF_DIANA, NECKLACE_OF_DIANA);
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
			case "ev_missmr_diana_q10506_03.htm":
			case "ev_missmr_diana_q10506_04.htm":
			{
				if (qs.isCreated())
				{
					htmltext = event;
				}
				break;
			}
			case "ev_missmr_diana_q10506_05.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					break;
				}
				
				qs.startQuest();
				htmltext = event;
				break;
			}
			case "ev_missmr_diana_q10506_10.htm":
			{
				if (!qs.isCond(4))
				{
					break;
				}
				
				giveItems(player, DIANAS_RECOMMENDATION, 1);
				qs.exitQuest(false, true);
				htmltext = event;
				break;
			}
		}
		
		return htmltext;
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		switch (npc.getId())
		{
			case MIST_TERROR:
			{
				final QuestState qs = getRandomPartyMemberState(killer, 1, 3, npc);
				if ((qs != null) && (getRandom(1000) < EARRING_CHANCE))
				{
					giveItems(qs.getPlayer(), EARRING_OF_DIANA, 1);
					qs.setCond(2, true);
				}
				break;
			}
			case POISONOUS_THORNLEG:
			{
				final QuestState qs = getRandomPartyMemberState(killer, 2, 3, npc);
				if ((qs != null) && (getRandom(1000) < RING_CHANCE))
				{
					giveItems(qs.getPlayer(), RING_OF_DIANA, 1);
					qs.setCond(3, true);
				}
				break;
			}
			case MONSTER_EYE_SEARCHER:
			{
				final QuestState qs = getRandomPartyMemberState(killer, 3, 3, npc);
				if (qs != null)
				{
					giveItems(qs.getPlayer(), NECKLACE_OF_DIANA, 1);
					qs.setCond(4, true);
				}
				break;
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
				htmltext = "ev_missmr_diana_q10506_01.htm";
				break;
			}
			case State.STARTED:
			{
				switch (qs.getCond())
				{
					case 1:
					{
						htmltext = "ev_missmr_diana_q10506_06.htm";
						break;
					}
					case 2:
					{
						htmltext = "ev_missmr_diana_q10506_07.htm";
						break;
					}
					case 3:
					{
						htmltext = "ev_missmr_diana_q10506_08.htm";
						break;
					}
					case 4:
					{
						htmltext = "ev_missmr_diana_q10506_09.htm";
						break;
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
	
	@Override
	public Set<NpcLogListHolder> getNpcLogList(Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs != null) && qs.isCond(4))
		{
			final Set<NpcLogListHolder> holder = new HashSet<>(1);
			holder.add(new NpcLogListHolder(NpcStringId.TALK_TO_DIANA.getId(), true, 0));
			return holder;
		}
		
		return super.getNpcLogList(player);
	}
}
