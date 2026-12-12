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
package ai.others.NewbieTravelToken;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.l2jmobius.gameserver.entity.Location;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Script;

/**
 * Newbie Guide teleport between the Newbie Towns.<br>
 * Free for characters below level 20, each guide offering the other five towns (retail newbie_guide TELEPORT_REQUESTED).
 * @author Mobius
 */
public class NewbieTravelToken extends Script
{
	// Transformations that cannot use the teleport (Seven Signs quest).
	private static final int TRANSFORMATION_1 = 111;
	private static final int TRANSFORMATION_2 = 112;
	private static final int TRANSFORMATION_3 = 124;
	
	// Newbie Towns.
	private static final Map<String, Location> TOWNS = new HashMap<>();
	
	// Newbie Guide - towns offered.
	private static final Map<Integer, List<String>> GUIDES = new HashMap<>();
	
	private NewbieTravelToken()
	{
		TOWNS.put("DE", new Location(12111, 16686, -4582)); // Dark Elf Village
		TOWNS.put("DW", new Location(115632, -177996, -905)); // Dwarven Village
		TOWNS.put("EV", new Location(45475, 48359, -3060)); // Elven Village
		TOWNS.put("OV", new Location(-45032, -113598, -192)); // Orc Village
		TOWNS.put("KV", new Location(-119697, 44532, 380)); // Kamael Village
		TOWNS.put("TI", new Location(-84081, 243227, -3723)); // Talking Island Village
		
		GUIDES.put(30598, List.of("DE", "DW", "EV", "OV", "KV")); // Talking Island Village
		GUIDES.put(30599, List.of("DE", "DW", "TI", "OV", "KV")); // Elven Village
		GUIDES.put(30600, List.of("DW", "TI", "EV", "OV", "KV")); // Dark Elf Village
		GUIDES.put(30601, List.of("DE", "TI", "EV", "OV", "KV")); // Dwarven Village
		GUIDES.put(30602, List.of("DE", "DW", "TI", "EV", "KV")); // Orc Village
		GUIDES.put(32135, List.of("TI", "DE", "EV", "DW", "OV")); // Kamael Village
		
		for (int npcId : GUIDES.keySet())
		{
			addStartNpc(npcId);
			addTalkId(npcId);
		}
	}
	
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (npc == null)
		{
			return null;
		}
		
		final List<String> towns = GUIDES.get(npc.getId());
		if ((towns == null) || !towns.contains(event))
		{
			return null;
		}
		
		final String refusal = getRefusal(player);
		if (refusal != null)
		{
			return refusal;
		}
		
		player.teleToLocation(TOWNS.get(event));
		return null;
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		final String refusal = getRefusal(player);
		return refusal != null ? refusal : npc.getId() + ".htm";
	}
	
	/**
	 * Checks if the player may use the Newbie Guide teleport.
	 * @param player The player asking for the teleport.
	 * @return The refusal page, or {@code null} when the teleport is allowed.
	 */
	private String getRefusal(Player player)
	{
		if (player.getLevel() >= 20)
		{
			return "guide_teleport_over001.htm";
		}
		
		final int transformationId = player.getTransformationId();
		if ((transformationId == TRANSFORMATION_1) || (transformationId == TRANSFORMATION_2) || (transformationId == TRANSFORMATION_3))
		{
			return "q194_noteleport.htm";
		}
		
		return null;
	}
	
	public static void main(String[] args)
	{
		new NewbieTravelToken();
	}
}
