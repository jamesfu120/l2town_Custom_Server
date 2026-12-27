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
package events.DancingParty;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.l2jmobius.gameserver.data.xml.SkillData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.creature.Race;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.events.EventType;
import org.l2jmobius.gameserver.mechanics.events.ListenerRegisterType;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterEvent;
import org.l2jmobius.gameserver.mechanics.events.annotations.RegisterType;
import org.l2jmobius.gameserver.mechanics.events.holders.actor.player.OnPlayerLogin;
import org.l2jmobius.gameserver.mechanics.script.LongTimeEvent;
import org.l2jmobius.gameserver.mechanics.skill.Skill;
import org.l2jmobius.gameserver.mechanics.skill.enums.SkillFinishType;
import org.l2jmobius.gameserver.network.NpcStringId;
import org.l2jmobius.gameserver.network.serverpackets.ExShowScreenMessage;
import org.l2jmobius.gameserver.network.serverpackets.MagicSkillUse;

/**
 * This class handles the {@code DancingParty} event.<br>
 * The Dancing Cats bless a party of seven, better when it has three or more races in it.
 * @author Notorion
 */
public class DancingParty extends LongTimeEvent
{
	// NPCs
	private static final int[] DANCING_CATS =
	{
		34351,
		34352,
		34353,
		34354
	};
	
	// Skill
	private static final int DANCING_CATS_STYLE = 34304;
	
	// Misc
	private static final int FULL_PARTY = 7;
	private static final int MIN_RACES = 3;
	private static final int BUFF_RANGE = 1000;
	
	/**
	 * Private constructor for the {@code DancingParty} class.<br>
	 * It registers the Dancing Cats for dialogues and the login of players.
	 */
	private DancingParty()
	{
		addStartNpc(DANCING_CATS);
		addTalkId(DANCING_CATS);
		addFirstTalkId(DANCING_CATS);
	}
	
	/**
	 * Takes the buff of the cats from the online players when the event ends.
	 */
	@Override
	protected synchronized void stopEvent()
	{
		super.stopEvent();
		
		for (Player player : World.getPlayers())
		{
			player.stopSkillEffects(SkillFinishType.REMOVED, DANCING_CATS_STYLE);
		}
	}
	
	/**
	 * Takes the buff of the cats from a player who was offline when the event ended.
	 * @param event The player login event.
	 */
	@RegisterEvent(EventType.ON_PLAYER_LOGIN)
	@RegisterType(ListenerRegisterType.GLOBAL_PLAYERS)
	public void onPlayerLogin(OnPlayerLogin event)
	{
		if (!isEventPeriod())
		{
			event.getPlayer().stopSkillEffects(SkillFinishType.REMOVED, DANCING_CATS_STYLE);
		}
	}
	
	/**
	 * Blesses the party members near the cat when their leader brings the right party.
	 * @param event What the player asks for.
	 * @param npc The {@code Npc} the player talks to.
	 * @param player The {@code Player} who asks.
	 * @return The page to show, or {@code null} when none is needed.
	 */
	@Override
	public String onEvent(String event, Npc npc, Player player)
	{
		if (!event.equals("dance") || !isEventPeriod())
		{
			return null;
		}
		
		final Party party = player.getParty();
		if (party == null)
		{
			return "fail-noparty.htm";
		}
		
		if (!party.isLeader(player))
		{
			return "fail-notleader.htm";
		}
		
		final List<Player> members = new ArrayList<>();
		final Set<Race> races = EnumSet.noneOf(Race.class);
		boolean hasShineMaker = false;
		for (Player member : party.getMembers())
		{
			if ((member.getInstanceId() != npc.getInstanceId()) || (member.calculateDistance2D(npc) > BUFF_RANGE))
			{
				continue;
			}
			
			members.add(member);
			
			// A Shine Maker counts as a race of its own.
			final int baseClass = member.getBaseClass();
			if ((baseClass >= PlayerClass.DWARF_MAKER.getId()) && (baseClass <= PlayerClass.SHINE_MAKER.getId()))
			{
				hasShineMaker = true;
			}
			else
			{
				races.add(member.getRace());
			}
		}
		
		if (members.size() < FULL_PARTY)
		{
			return "fail-noparty.htm";
		}
		
		final int buffLevel = (races.size() + (hasShineMaker ? 1 : 0)) >= MIN_RACES ? 2 : 1;
		final Skill buff = SkillData.getInstance().getSkill(DANCING_CATS_STYLE, buffLevel);
		for (Player member : members)
		{
			// A stronger buff stays.
			if (member.getAffectedSkillLevel(DANCING_CATS_STYLE) > buffLevel)
			{
				continue;
			}
			
			npc.broadcastPacket(new MagicSkillUse(npc, member, DANCING_CATS_STYLE, buffLevel, 0, 0));
			buff.applyEffects(npc, member);
			showOnScreenMsg(member, NpcStringId.DANCE_TIME_SHOW_ME_WHAT_YA_GOT, ExShowScreenMessage.TOP_CENTER, 5000);
		}
		
		return "success.htm";
	}
	
	/**
	 * Shows the first page of the Dancing Cats.
	 * @param npc The {@code Npc} the player talks to.
	 * @param player The {@code Player} who starts the conversation.
	 * @return The first page.
	 */
	@Override
	public String onFirstTalk(Npc npc, Player player)
	{
		return "34351-01.htm";
	}
	
	/**
	 * This is the entry point for the {@code DancingParty} class.<br>
	 * It initializes a new instance of the event.
	 * @param args Command line arguments passed to the program.
	 */
	public static void main(String[] args)
	{
		new DancingParty();
	}
}
