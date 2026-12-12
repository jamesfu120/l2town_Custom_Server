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
package org.l2jmobius.gameserver.mechanics.captcha;

import java.util.HashMap;
import java.util.Map;

/**
 * Defines the punishments that can be applied to a character which failed the captcha validation.
 * @author Skache
 */
public enum CaptchaPunishment
{
	TELEPORT,
	KICK,
	JAIL,
	BAN;
	
	private static final Map<String, CaptchaPunishment> BY_NAME = new HashMap<>(values().length);
	static
	{
		for (CaptchaPunishment punishment : values())
		{
			BY_NAME.put(punishment.name().toLowerCase(), punishment);
		}
	}
	
	/**
	 * Finds a {@code CaptchaPunishment} based on its string name.<br>
	 * This method is case-insensitive.<br>
	 * It returns {@code TELEPORT} if the name is not found or is {@code null}.
	 * @param name The name of the punishment to search for.
	 * @return The matching {@code CaptchaPunishment} or {@code TELEPORT}.
	 */
	public static CaptchaPunishment findByName(String name)
	{
		return name == null ? TELEPORT : BY_NAME.getOrDefault(name.toLowerCase(), TELEPORT);
	}
}
