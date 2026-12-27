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
package org.l2jmobius.gameserver.entity.actor.request;

import java.util.Objects;

import org.l2jmobius.gameserver.entity.actor.Player;

/**
 * Marks a pending friend invitation on the invited {@code Player}.<br>
 * The active requester is shared with trade and duel requests, so it alone does not tell what is being answered.
 * @author JankisLT
 */
public class FriendRequest extends AbstractRequest
{
	private final Player _targetPlayer;
	
	/**
	 * Creates a new {@code FriendRequest} object.
	 * @param player The player who is sending the invitation.
	 * @param targetPlayer The player who is being invited.
	 */
	public FriendRequest(Player player, Player targetPlayer)
	{
		super(player);
		Objects.requireNonNull(targetPlayer);
		_targetPlayer = targetPlayer;
	}
	
	@Override
	public boolean isUsing(int objectId)
	{
		return false;
	}
	
	/**
	 * Removes this request from the target, unless a newer invitation has replaced it.
	 */
	@Override
	public void onTimeout()
	{
		super.onTimeout();
		if (_targetPlayer.getRequest(FriendRequest.class) == this)
		{
			_targetPlayer.removeRequest(FriendRequest.class);
		}
	}
}
