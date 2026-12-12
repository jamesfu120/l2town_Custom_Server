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
package ai.others.VillageMaster.ProofOfJustice;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.data.xml.MultisellData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the logic for the {@code ProofOfJustice} script.<br>
 * It manages the interactions and requirements for players participating in this specific event.
 * @author St3eT, Mobius
 */
public class ProofOfJustice extends Script
{
	// Items
	private static final int JUSTICE = 17822; // Proof of Justice
	
	// Misc
	private static final Map<Integer, List<PlayerClass>> CLASSLIST = new HashMap<>();
	static
	{
		CLASSLIST.put(30505, Arrays.asList(PlayerClass.DESTROYER, PlayerClass.TYRANT, PlayerClass.OVERLORD, PlayerClass.WARCRYER));
		CLASSLIST.put(30504, Arrays.asList(PlayerClass.BOUNTY_HUNTER, PlayerClass.WARSMITH));
		CLASSLIST.put(30288, Arrays.asList(PlayerClass.GLADIATOR, PlayerClass.WARLORD, PlayerClass.PALADIN, PlayerClass.DARK_AVENGER, PlayerClass.TREASURE_HUNTER, PlayerClass.HAWKEYE));
		CLASSLIST.put(30297, Arrays.asList(PlayerClass.SHILLIEN_KNIGHT, PlayerClass.BLADEDANCER, PlayerClass.ABYSS_WALKER, PlayerClass.PHANTOM_RANGER, PlayerClass.SPELLHOWLER, PlayerClass.PHANTOM_SUMMONER, PlayerClass.SHILLIEN_ELDER));
		CLASSLIST.put(30158, Arrays.asList(PlayerClass.SPELLSINGER, PlayerClass.ELEMENTAL_SUMMONER, PlayerClass.ELDER));
		CLASSLIST.put(30155, Arrays.asList(PlayerClass.TEMPLE_KNIGHT, PlayerClass.SWORDSINGER, PlayerClass.PLAINS_WALKER, PlayerClass.SILVER_RANGER));
		CLASSLIST.put(30289, Arrays.asList(PlayerClass.SORCERER, PlayerClass.NECROMANCER, PlayerClass.WARLOCK, PlayerClass.BISHOP, PlayerClass.PROPHET));
		CLASSLIST.put(32196, Arrays.asList(PlayerClass.BERSERKER, PlayerClass.MALE_SOULBREAKER, PlayerClass.FEMALE_SOULBREAKER, PlayerClass.ARBALESTER));
	}
	
	/**
	 * Private constructor for the {@code ProofOfJustice} class.<br>
	 * This prevents other classes from creating new instances of this script.<br>
	 * It initializes the required NPC and talk IDs during class loading.
	 */
	private ProofOfJustice()
	{
		addStartNpc(CLASSLIST.keySet());
		addTalkId(CLASSLIST.keySet());
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * It checks if the player meets the required class and item requirements.<br>
	 * If all conditions are met, it opens the multisell shop.
	 * @param npc The {@code Npc} that is being interacted with.
	 * @param player The {@code Player} who initiated the conversation.
	 * @return A string representing the HTML file to display or the result of the super method.
	 */
	@Override
	public String onTalk(Npc npc, Player player)
	{
		if (player.getPlayerClass().level() < 2)
		{
			return npc.getId() + "-noclass.html";
		}
		else if (!hasAtLeastOneQuestItem(player, JUSTICE))
		{
			return npc.getId() + "-noitem.html";
		}
		else if (!CLASSLIST.get(npc.getId()).contains(player.getPlayerClass()))
		{
			return npc.getId() + "-no.html";
		}
		
		MultisellData.getInstance().separateAndSend(718, player, npc, false);
		return super.onTalk(npc, player);
	}
	
	/**
	 * This is the entry point for the {@code ProofOfJustice} application.<br>
	 * It initializes a new instance of the {@code ProofOfJustice} class.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new ProofOfJustice();
	}
}
