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
package org.l2jmobius.gameserver.mechanics.skill;

import java.util.HashMap;
import java.util.Map;

/**
 * This enum defines the various types of abnormal visual effects.<br>
 * It is used to identify specific visual states for skills and mechanics.
 * @author NosBit, Mobius
 */
public enum AbnormalVisualEffect
{
	NONE(0, 0x0, 0),
	DOT_BLEEDING(1, 0x1, 0),
	DOT_POISON(2, 0x2, 0),
	DOT_FIRE(3, 0x4, 0),
	DOT_WATER(4, 0x8, 0),
	DOT_WIND(5, 0x10, 0),
	DOT_SOIL(6, 0x20, 0),
	STUN(7, 0x40, 0),
	SLEEP(8, 0x80, 0),
	SILENCE(9, 0x100, 0),
	ROOT(10, 0x200, 0),
	PARALYZE(11, 0x400, 0),
	FLESH_STONE(12, 0x800, 0),
	DOT_MP(13, 0x1000, 0),
	BIG_HEAD(14, 0x2000, 0),
	DOT_FIRE_AREA(15, 0x4000, 0),
	CHANGE_TEXTURE(16, 0x8000, 0),
	BIG_BODY(17, 0x10000, 0),
	FLOATING_ROOT(18, 0x20000, 0),
	DANCE_STUN(19, 0x40000, 0),
	GHOST_STUN(20, 0x80000, 0),
	STEALTH(21, 0x100000, 0),
	SEIZURE1(22, 0x200000, 0),
	SEIZURE2(23, 0x400000, 0),
	MAGIC_SQUARE(24, 0x800000, 0),
	FREEZING(25, 0x1000000, 0),
	SHAKE(26, 0x2000000, 0),
	ULTIMATE_DEFENCE(28, 0x8000000, 0),
	VP_UP(29, 0x10000000, 0),
	VP_KEEP(29, 0x10000000, 0), // TODO: Unknown ClientID
	REAL_TARGET(30, 0x20000000, 0),
	DEATH_MARK(31, 0x40000000, 0),
	TURN_FLEE(32, 0x80000000, 0),
	INVINCIBILITY(33, 0x1, 1),
	AIR_BATTLE_SLOW(34, 0x2, 1),
	AIR_BATTLE_ROOT(35, 0x4, 1),
	CHANGE_WP(36, 0x8, 1), // Baggetta.
	CHANGE_HAIR_G(37, 0x10, 1), // Gold Afro
	CHANGE_HAIR_P(38, 0x20, 1), // Pink Afro
	CHANGE_HAIR_B(39, 0x40, 1), // Black Afro
	UNKNOWN_40(40, 0x80, 1),
	STIGMA_OF_SILEN(41, 0x100, 1),
	SPEED_DOWN(42, 0x200, 1),
	FROZEN_PILLAR(43, 0x400, 1),
	CHANGE_VES_S(44, 0x800, 1),
	CHANGE_VES_C(45, 0x1000, 1),
	CHANGE_VES_D(46, 0x2000, 1),
	TIME_BOMB(47, 0x4000, 1),
	MP_SHIELD(48, 0x8000, 1),
	AIRBIND(49, 0x10000, 1),
	CHANGEBODY(50, 0x20000, 1),
	KNOCKDOWN(51, 0x40000, 1),
	NAVIT_ADVENT(52, 0x80000, 1), // Crashes the client.
	KNOCKBACK(53, 0x100000, 1),
	CHANGE_7ANNIVERSARY(54, 0x200000, 1),
	ON_SPOT_MOVEMENT(55, 0x400000, 1),
	DEPORT(56, 0x800000, 1),
	AURA_BUFF(57, 0x1000000, 1),
	AURA_BUFF_SELF(58, 0x2000000, 1),
	AURA_DEBUFF(59, 0x8000000, 1),
	AURA_DEBUFF_SELF(60, 0x10000000, 1),
	HURRICANE(61, 0x20000000, 1),
	HURRICANE_SELF(62, 0x40000000, 1),
	BLACK_MARK(63, 0x80000000, 1),
	BR_SOUL_AVATAR(64, 0x1, 2),
	CHANGE_GRADE_B(65, 0x2, 2),
	BR_BEAM_SWORD_ONEHAND(66, 0x4, 2),
	BR_BEAM_SWORD_DUAL(67, 0x8, 2),
	NO_CHAT(68, 0x10, 2),
	HERB_PA_UP(69, 0x20, 2),
	HERB_MA_UP(70, 0x40, 2),
	SEED_TALISMAN1(71, 0x80, 2),
	// Unused?
	SEED_TALISMAN2(72, 0x100, 2),
	SEED_TALISMAN3(73, 0x200, 2),
	SEED_TALISMAN4(74, 0x400, 2),
	SEED_TALISMAN5(75, 0x800, 2),
	SEED_TALISMAN6(76, 0x1000, 2),
	CURIOUS_HOUSE(77, 0x2000, 2),
	NGRADE_CHANGE(78, 0x4000, 2),
	DGRADE_CHANGE(79, 0x8000, 2),
	CGRADE_CHANGE(80, 0x10000, 2),
	BGRADE_CHANGE(81, 0x20000, 2),
	AGRADE_CHANGE(82, 0x40000, 2),
	SWEET_ICE_FLAKES(83, 0x80000, 2),
	FANTASY_ICE_FLAKES(84, 0x100000, 2),
	CHANGE_XMAS(85, 0x200000, 2),
	CARD_PC_DECO(86, 0x400000, 2),
	CHANGE_DINOS(87, 0x800000, 2),
	CHANGE_VALENTINE(88, 0x1000000, 2),
	CHOCOLATE(89, 0x2000000, 2),
	CANDY(90, 0x8000000, 2),
	COOKIE(91, 0x10000000, 2),
	STARS_0(92, 0x20000000, 2),
	STARS_1(93, 0x40000000, 2),
	STARS_2(94, 0x80000000, 2);
	
	private final int _clientId;
	private final int _mask;
	private final int _type;
	
	/**
	 * Creates a new instance of an {@code AbnormalVisualEffect}.<br>
	 * This constructor initializes the effect with specific client and mask values.
	 * @param clientId The unique identifier for the client side effect.
	 * @param mask The bitmask used to identify the effect type.
	 * @param type The category or classification of the visual effect.
	 */
	AbnormalVisualEffect(int clientId, int mask, int type)
	{
		_clientId = clientId;
		_mask = mask;
		_type = type;
	}
	
	/**
	 * Retrieves the unique client identifier for this effect.<br>
	 * This value is used to identify the visual effect on the client side.
	 * @return The {@code int} ID of the client effect.
	 */
	public int getClientId()
	{
		return _clientId;
	}
	
	/**
	 * Retrieves the internal type identifier for this effect.<br>
	 * This value is used to distinguish between different categories of visual effects.
	 * @return The {@code int} type value associated with this {@code AbnormalVisualEffect}.
	 */
	public int getType()
	{
		return _type;
	}
	
	/**
	 * Retrieves the bitmask associated with this effect.<br>
	 * This value is used to identify specific visual states.
	 * @return the integer mask of the effect.
	 */
	public int getMask()
	{
		return _mask;
	}
	
	private static final Map<String, AbnormalVisualEffect> NAME_LOOKUP = new HashMap<>(AbnormalVisualEffect.values().length);
	static
	{
		for (AbnormalVisualEffect ave : values())
		{
			NAME_LOOKUP.put(ave.name().toLowerCase(), ave);
		}
	}
	
	/**
	 * Finds an {@code AbnormalVisualEffect} by its string name.<br>
	 * The search is case-insensitive.
	 * @param name The name of the effect to find.
	 * @return The matching {@code AbnormalVisualEffect} or {@code null} if not found.
	 */
	public static AbnormalVisualEffect findByName(String name)
	{
		return name == null ? null : NAME_LOOKUP.get(name.toLowerCase());
	}
}
