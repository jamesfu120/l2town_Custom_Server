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
package org.l2jmobius.gameserver.entity.actor.instance;

import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.templates.CreatureTemplate;
import org.l2jmobius.gameserver.managers.WorldStatisticsManager;
import org.l2jmobius.gameserver.managers.WorldStatisticsManager.Ranking;
import org.l2jmobius.gameserver.mechanics.statistics.StatisticType;
import org.l2jmobius.gameserver.mechanics.statistics.StatisticType.ParamKind;
import org.l2jmobius.gameserver.mechanics.statistics.StatueAppearance;
import org.l2jmobius.gameserver.mechanics.statistics.StatueHolder;
import org.l2jmobius.gameserver.network.serverpackets.ActionFailed;
import org.l2jmobius.gameserver.network.serverpackets.statistics.ClanStatueInfo;
import org.l2jmobius.gameserver.network.serverpackets.statistics.ExLoadStatHotLink;
import org.l2jmobius.gameserver.network.serverpackets.statistics.StatueInfo;
import org.l2jmobius.gameserver.util.StatSet;

/**
 * Museum statue of the top ranked player or clan of one statistic.<br>
 * Clicking it opens the client hot link ranking window.
 * @author Mobius
 */
public class Statue extends StaticObject
{
	private static final int RAID_PARAM_OFFSET = 1000000;
	
	private final StatueHolder _holder;
	private final StatueAppearance _appearance;
	private final int _actionFrame;
	private final int _clanId;
	
	/**
	 * Creates a player statue.
	 * @param holder The pedestal.
	 * @param appearance The look of the honored player.
	 * @param actionFrame The frozen social action frame.
	 */
	public Statue(StatueHolder holder, StatueAppearance appearance, int actionFrame)
	{
		super(new CreatureTemplate(new StatSet()), holder.getId());
		_holder = holder;
		_appearance = appearance;
		_actionFrame = actionFrame;
		_clanId = 0;
		setName(appearance.getName());
	}
	
	/**
	 * Creates a clan statue.
	 * @param holder The pedestal.
	 * @param clanId The honored clan id.
	 * @param clanName The honored clan name.
	 */
	public Statue(StatueHolder holder, int clanId, String clanName)
	{
		super(new CreatureTemplate(new StatSet()), holder.getId());
		_holder = holder;
		_appearance = null;
		_actionFrame = 0;
		_clanId = clanId;
		setName(clanName);
	}
	
	public StatueHolder getHolder()
	{
		return _holder;
	}
	
	public StatueAppearance getAppearance()
	{
		return _appearance;
	}
	
	public int getActionFrame()
	{
		return _actionFrame;
	}
	
	/**
	 * @return The honored clan id, 0 for player statues.
	 */
	@Override
	public int getClanId()
	{
		return _clanId;
	}
	
	public boolean isClanStatue()
	{
		return _clanId > 0;
	}
	
	/**
	 * @return The statistic parameter as the client expects it, raid npc ids carry the client offset.
	 */
	public int getClientParam()
	{
		final int param = _holder.getParam();
		return _holder.getType().getParamKind() == ParamKind.RAID ? param + RAID_PARAM_OFFSET : param;
	}
	
	@Override
	public void sendInfo(Player player)
	{
		if (isClanStatue())
		{
			player.sendPacket(new ClanStatueInfo(this));
		}
		else
		{
			player.sendPacket(new StatueInfo(this));
		}
	}
	
	@Override
	public void onAction(Player player, boolean interact)
	{
		if (player.getTarget() != this)
		{
			player.setTarget(this);
		}
		else if (interact)
		{
			if (!player.isInsideRadius2D(this, INTERACTION_DISTANCE))
			{
				player.getAI().setIntentionInteract(this);
			}
			else
			{
				final StatisticType type = _holder.getType();
				final Ranking ranking = WorldStatisticsManager.getInstance().getRanking(type, _holder.getParam());
				player.sendPacket(new ExLoadStatHotLink(type.getId(), getClientParam(), ranking.getMonth(), ranking.getTotal()));
			}
		}
		
		player.sendPacket(ActionFailed.STATIC_PACKET);
	}
}
