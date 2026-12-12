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
package ai.others.VillageMaster.ProofOfCourage;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.l2jmobius.gameserver.data.xml.MultisellData;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * This class handles the logic for the {@code ProofOfCourage} script.<br>
 * It manages the interactions and requirements for players completing this specific challenge.
 * @author St3eT, Mobius
 */
public class ProofOfCourage extends Script
{
	// Misc
	private static final Map<Integer, List<PlayerClass>> CLASSLIST = new HashMap<>();
	static
	{
		CLASSLIST.put(32146, Arrays.asList(PlayerClass.TROOPER, PlayerClass.WARDER));
		CLASSLIST.put(32147, Arrays.asList(PlayerClass.ELVEN_KNIGHT, PlayerClass.ELVEN_SCOUT, PlayerClass.ELVEN_WIZARD, PlayerClass.ORACLE));
		CLASSLIST.put(32150, Arrays.asList(PlayerClass.ORC_RAIDER, PlayerClass.ORC_MONK));
		CLASSLIST.put(32153, Arrays.asList(PlayerClass.WARRIOR, PlayerClass.KNIGHT, PlayerClass.ROGUE, PlayerClass.WIZARD, PlayerClass.CLERIC));
		CLASSLIST.put(32157, Arrays.asList(PlayerClass.SCAVENGER, PlayerClass.ARTISAN));
		CLASSLIST.put(32160, Arrays.asList(PlayerClass.PALUS_KNIGHT, PlayerClass.ASSASSIN, PlayerClass.DARK_WIZARD, PlayerClass.SHILLIEN_ORACLE));
	}
	
	/**
	 * Private constructor for the {@code ProofOfCourage} class.<br>
	 * This constructor initializes the script by registering NPCs and talk IDs.<br>
	 * It uses the keys from the {@code CLASSLIST} map to set up the required data.
	 */
	private ProofOfCourage()
	{
		final Set<Integer> keySet = CLASSLIST.keySet();
		addStartNpc(keySet);
		addTalkId(keySet);
	}
	
	/**
	 * Handles the interaction when a {@code Player} talks to an {@code Npc}.<br>
	 * It checks if the player has a valid class and belongs to the correct group.<br>
	 * If requirements are met, it opens a specific shop interface.
	 * @param npc The {@code Npc} being interacted with.
	 * @param talker The {@code Player} initiating the conversation.
	 * @return A {@code String} representing the HTML file to display.
	 */
	@Override
	public String onTalk(Npc npc, Player talker)
	{
		if (talker.getPlayerClass().level() == 0)
		{
			return npc.getId() + "-noclass.html";
		}
		else if (!CLASSLIST.get(npc.getId()).contains(talker.getPlayerClass()))
		{
			return npc.getId() + "-no.html";
		}
		
		MultisellData.getInstance().separateAndSend(717, talker, npc, false);
		return super.onTalk(npc, talker);
	}
	
	/**
	 * This is the entry point for the {@code ProofOfCourage} application.<br>
	 * It initializes a new instance of the {@code ProofOfCourage} class.
	 * @param args A list of command line arguments.
	 */
	public static void main(String[] args)
	{
		new ProofOfCourage();
	}
}
