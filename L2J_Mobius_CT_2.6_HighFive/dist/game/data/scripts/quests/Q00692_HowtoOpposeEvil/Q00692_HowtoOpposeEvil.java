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
package quests.Q00692_HowtoOpposeEvil;

import java.util.HashMap;
import java.util.Map;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestSound;
import org.l2jmobius.gameserver.mechanics.script.QuestState;

/**
 * How to Oppose Evil (692)
 * @author Mobius, Trevor The Third
 */
public class Q00692_HowtoOpposeEvil extends Quest
{
	// NPCs
	private static final int DILIOS = 32549;
	private static final int KIRKLAN = 32550;
	
	// Items
	private static final int LEKONS_CERTIFICATE = 13857;
	private static final int[] QUEST_ITEMS =
	{
		13863,
		13864,
		13865,
		13866,
		13867,
		15535,
		15536
	};
	
	// Misc
	private static final int MIN_LEVEL = 75;
	private static final int BATCH_COUNT = 5;
	private static final int ADENA_PER_ITEM = 600;
	
	// The item the mob sheds, the chance out of 1000, then how many drop.
	private static final Map<Integer, int[]> MONSTERS = new HashMap<>();
	static
	{
		// @formatter:off
		// Seed of Infinity
		MONSTERS.put(22509, new int[] { 13863, 983, 1 }); // is1_silen_ravager
		MONSTERS.put(22510, new int[] { 13863, 877, 1 }); // is1_death_scout
		MONSTERS.put(22511, new int[] { 13863, 895, 1 }); // is1_silen_deciple
		MONSTERS.put(22512, new int[] { 13863, 935, 1 }); // is1_bone_creeper
		MONSTERS.put(22513, new int[] { 13863, 952, 1 }); // is1_corpse_shambler
		MONSTERS.put(22514, new int[] { 13863, 838, 1 }); // is1_soul_harvester
		MONSTERS.put(22515, new int[] { 13863, 773, 1 }); // is1_soul_wagon
		MONSTERS.put(22516, new int[] { 13863, 689, 1 }); // td_ravager_2lv
		MONSTERS.put(22517, new int[] { 13863, 610, 1 }); // dc_disciple_2lv
		MONSTERS.put(22518, new int[] { 13863, 618, 1 }); // dc_deathscout_2lv
		MONSTERS.put(22519, new int[] { 13863, 682, 1 }); // td_corpseshambler_2lv
		MONSTERS.put(22520, new int[] { 13863, 661, 1 }); // td_bonecreeper_2lv
		MONSTERS.put(22521, new int[] { 13863, 652, 1 }); // con_soulharvester_2lv
		MONSTERS.put(22522, new int[] { 13863, 609, 1 }); // spc_soulwagon_2lv_a
		MONSTERS.put(22524, new int[] { 13863, 672, 1 }); // dealer_deathslayer_1lv
		MONSTERS.put(22525, new int[] { 13863, 684, 1 }); // dealer_deathslayer_2lv
		MONSTERS.put(22526, new int[] { 13863, 691, 1 }); // debuff_deathslayer_1lv
		MONSTERS.put(22527, new int[] { 13863, 703, 1 }); // debuff_deathslayer_2lv
		MONSTERS.put(22528, new int[] { 13863, 872, 1 }); // tank_deathknight_1lv
		MONSTERS.put(22529, new int[] { 13863, 887, 1 }); // tank_deathknight_2lv
		MONSTERS.put(22530, new int[] { 13863, 696, 1 }); // charger_deathknight_1lv
		MONSTERS.put(22531, new int[] { 13863, 708, 1 }); // charger_deathknight_2lv
		MONSTERS.put(22532, new int[] { 13863, 658, 1 }); // dot_lich_1lv
		MONSTERS.put(22533, new int[] { 13863, 669, 1 }); // dot_lich_2lv
		MONSTERS.put(22534, new int[] { 13863, 627, 1 }); // cc_lich_1lv
		MONSTERS.put(22535, new int[] { 13863, 638, 1 }); // cc_lich_2lv
		// Seed of Destruction
		MONSTERS.put(22536, new int[] { 13865, 742, 1 }); // draconian_eliteguard
		MONSTERS.put(22537, new int[] { 13865, 157, 1 }); // draconian_archmage
		MONSTERS.put(22538, new int[] { 13865, 215, 1 }); // draconian_legatus
		MONSTERS.put(22539, new int[] { 13865, 222, 1 }); // draconian_primus_plius
		MONSTERS.put(22540, new int[] { 13865, 188, 1 }); // draconian_centurion
		MONSTERS.put(22541, new int[] { 13865, 195, 1 }); // draconian_legionarii
		MONSTERS.put(22542, new int[] { 13865, 445, 1 }); // draconian_officer_leader
		MONSTERS.put(22543, new int[] { 13865, 181, 1 }); // draconian_officer
		MONSTERS.put(22544, new int[] { 13865, 198, 1 }); // draconian_mage
		MONSTERS.put(22546, new int[] { 13865, 139, 1 }); // draconian_berserker
		MONSTERS.put(22547, new int[] { 13865, 223, 1 }); // draconian_healer
		MONSTERS.put(22548, new int[] { 13865, 223, 1 }); // draconian_peltast
		MONSTERS.put(22549, new int[] { 13865, 223, 1 }); // draconian_peltast_fix
		MONSTERS.put(22571, new int[] { 13865, 217, 2 }); // draconian_archmage_ret
		MONSTERS.put(22572, new int[] { 13865, 856, 3 }); // draconian_legatus_ret
		MONSTERS.put(22573, new int[] { 13865, 787, 1 }); // draconian_primus_p_ret
		MONSTERS.put(22574, new int[] { 13865, 665, 1 }); // draconian_centurion_ret
		MONSTERS.put(22575, new int[] { 13865, 688, 1 }); // draconian_legionarii_ret
		MONSTERS.put(22576, new int[] { 13865, 296, 1 }); // draconian_officer_l_ret
		MONSTERS.put(22577, new int[] { 13865, 300, 1 }); // draconian_officer_ret
		MONSTERS.put(22578, new int[] { 13865, 342, 1 }); // draconian_mage_ret
		MONSTERS.put(22579, new int[] { 13865, 359, 1 }); // draconian_berserker_ret
		MONSTERS.put(22580, new int[] { 13865, 234, 1 }); // draconian_healer_ret
		MONSTERS.put(22581, new int[] { 13865, 389, 1 }); // draconian_peltast_ret
		MONSTERS.put(22582, new int[] { 13865, 389, 1 }); // draconian_peltast_r_fix
		MONSTERS.put(22583, new int[] { 13865, 305, 1 }); // draconian_offi_l_r_fix
		MONSTERS.put(22584, new int[] { 13865, 315, 1 }); // draconian_offi_r_fix
		MONSTERS.put(22585, new int[] { 13865, 203, 1 }); // draconian_mage_ret_fix
		MONSTERS.put(22586, new int[] { 13865, 898, 3 }); // draconian_legatus_r_fix
		MONSTERS.put(22587, new int[] { 13865, 815, 1 }); // draconian_primus_p_r_fix
		MONSTERS.put(22588, new int[] { 13865, 612, 1 }); // draconian_cen_r_fix
		MONSTERS.put(22589, new int[] { 13865, 633, 1 }); // draconian_leg_r_fix
		MONSTERS.put(22591, new int[] { 13865, 185, 1 }); // draconian_officer_l_fix
		MONSTERS.put(22592, new int[] { 13865, 188, 1 }); // draconian_officer_fix
		MONSTERS.put(22593, new int[] { 13865, 205, 1 }); // draconian_mage_fix
		MONSTERS.put(22594, new int[] { 13865, 816, 1 }); // draconian_legatus_fix
		MONSTERS.put(22595, new int[] { 13865, 839, 5 }); // draconian_primus_p_fix
		MONSTERS.put(22596, new int[] { 13865, 202, 1 }); // draconian_centurion_fix
		// Seed of Annihilation
		MONSTERS.put(22746, new int[] { 15536, 165, 1 }); // bgurent
		MONSTERS.put(22747, new int[] { 15536, 165, 1 }); // brakian
		MONSTERS.put(22748, new int[] { 15536, 165, 1 }); // groykhan
		MONSTERS.put(22749, new int[] { 15536, 165, 1 }); // traikhan
		MONSTERS.put(22750, new int[] { 15536, 12, 1 }); // elite_bgurent
		MONSTERS.put(22751, new int[] { 15536, 12, 1 }); // elite_brakian
		MONSTERS.put(22752, new int[] { 15536, 12, 1 }); // elite_groykhan
		MONSTERS.put(22753, new int[] { 15536, 12, 1 }); // elite_traikhan
		MONSTERS.put(22754, new int[] { 15536, 165, 1 }); // turtlian
		MONSTERS.put(22755, new int[] { 15536, 165, 1 }); // krakian
		MONSTERS.put(22756, new int[] { 15536, 165, 1 }); // tardion
		MONSTERS.put(22757, new int[] { 15536, 12, 1 }); // elite_turtlian
		MONSTERS.put(22758, new int[] { 15536, 12, 1 }); // elite_krakian
		MONSTERS.put(22759, new int[] { 15536, 12, 1 }); // elite_tardion
		MONSTERS.put(22760, new int[] { 15536, 165, 1 }); // karnibi
		MONSTERS.put(22761, new int[] { 15536, 165, 1 }); // kiriona
		MONSTERS.put(22762, new int[] { 15536, 165, 1 }); // caiona
		MONSTERS.put(22763, new int[] { 15536, 12, 1 }); // elite_karnibi
		MONSTERS.put(22764, new int[] { 15536, 12, 1 }); // elite_kiriona
		MONSTERS.put(22765, new int[] { 15536, 12, 1}); // elite_caiona
		// @formatter:on
	}
	
	public Q00692_HowtoOpposeEvil()
	{
		super(692);
		addStartNpc(DILIOS);
		addTalkId(DILIOS, KIRKLAN);
		addKillId(MONSTERS.keySet());
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, false);
		if (qs == null)
		{
			return null;
		}
		
		switch (event)
		{
			case "32549-02.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				return event;
			}
			case "32549-03.htm":
			{
				if (!qs.isCreated() || (player.getLevel() < MIN_LEVEL))
				{
					return null;
				}
				
				qs.startQuest();
				return event;
			}
			case "32550-02.htm":
			case "32550-03.htm":
			{
				if (!qs.isCond(2))
				{
					return null;
				}
				
				return event;
			}
		}
		
		if (!qs.isStarted())
		{
			return null;
		}
		
		if (event.equals("32550-04.htm"))
		{
			if (!qs.isCond(2))
			{
				return null;
			}
			
			qs.setCond(3, true);
			return event;
		}
		
		if (!qs.isCond(3))
		{
			return null;
		}
		
		switch (event)
		{
			case "32550-07.htm":
			{
				return tradeBatch(player, 13863, 13796) ? event : "32550-08.htm";
			}
			case "32550-12.htm":
			{
				return tradeBatch(player, 13865, 13841) ? event : "32550-13.htm";
			}
			case "32550-17.htm":
			{
				return tradeBatch(player, 15536, 15486) ? event : "32550-18.htm";
			}
			case "32550-09.htm":
			{
				return sellStock(player, 13866) ? event : "32550-10.htm";
			}
			case "32550-14.htm":
			{
				return sellStock(player, 13867) ? event : "32550-15.htm";
			}
			case "32550-19.htm":
			{
				return sellStock(player, 15535) ? event : "32550-20.htm";
			}
			case "32550-21.htm":
			{
				qs.exitQuest(true, true);
				return event;
			}
		}
		
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final QuestState qs = getQuestState(player, true);
		if (qs.isCreated() && (npc.getId() == DILIOS))
		{
			return player.getLevel() >= MIN_LEVEL ? "32549-01.htm" : "32549-00.htm";
		}
		
		if (!qs.isStarted())
		{
			return getNoQuestMsg(player);
		}
		
		if (npc.getId() == DILIOS)
		{
			if (qs.isCond(1) && hasQuestItems(player, LEKONS_CERTIFICATE))
			{
				takeItems(player, LEKONS_CERTIFICATE, -1);
				qs.setCond(2, true);
				return "32549-04.htm";
			}
			
			if (qs.isCond(1))
			{
				return "32549-03a.htm";
			}
			
			return qs.isCond(2) ? "32549-05.htm" : getNoQuestMsg(player);
		}
		
		if (qs.isCond(2))
		{
			return "32550-01.htm";
		}
		
		if (!qs.isCond(3))
		{
			return getNoQuestMsg(player);
		}
		
		// Kirklan opens the counter only for someone carrying something to trade.
		return hasAtLeastOneQuestItem(player, QUEST_ITEMS) ? "32550-05.htm" : "32550-04.htm";
	}
	
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		// The killer is listed twice in the draw pool, so they weigh double against each party member.
		final QuestState qs = getRandomPartyMemberState(killer, 3, 2, npc);
		if (qs == null)
		{
			return;
		}
		
		final int[] drop = MONSTERS.get(npc.getId());
		if (getRandom(1000) >= drop[1])
		{
			return;
		}
		
		final Player member = qs.getPlayer();
		giveItems(member, drop[0], drop[2]);
		playSound(member, QuestSound.ITEMSOUND_QUEST_ITEMGET);
	}
	
	// Five materials buy one component, one batch per visit.
	private boolean tradeBatch(Player player, int itemId, int rewardId)
	{
		if (getQuestItemsCount(player, itemId) < BATCH_COUNT)
		{
			return false;
		}
		
		takeItems(player, itemId, BATCH_COUNT);
		giveItems(player, rewardId, 1);
		return true;
	}
	
	// The odds and ends go for a flat rate, and Kirklan takes the whole stock.
	private boolean sellStock(Player player, int itemId)
	{
		final long count = getQuestItemsCount(player, itemId);
		if (count == 0)
		{
			return false;
		}
		
		takeItems(player, itemId, -1);
		giveAdena(player, count * ADENA_PER_ITEM, true);
		return true;
	}
}
