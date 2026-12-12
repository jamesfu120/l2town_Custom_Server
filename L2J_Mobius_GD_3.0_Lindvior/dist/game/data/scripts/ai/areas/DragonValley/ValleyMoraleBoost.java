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
package ai.areas.DragonValley;

import java.util.EnumMap;

import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.actor.enums.player.PlayerClass;
import org.l2jmobius.gameserver.entity.groups.Party;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.holders.SkillHolder;

/**
 * This class handles the party morale-boost reward granted for killing spoil-flagged monsters within the {@code DragonValley} area.<br>
 * The herb-drop reward and spawn animation for the same monster set are handled separately by {@link ValleyMoraleBoost}.
 * @author Trevor The Third
 */
public class ValleyMoraleBoost extends Script
{
	// NPC
	private static final int MESMER_DRAKE = 22820;
	private static final int DRAKOS_WARRIOR = 22822;
	private static final int DRAKOS_ASSASSIN = 22823;
	private static final int DRAKOS_GUARDIAN = 22824;
	private static final int GIANT_SCORPION_BONES = 22825;
	private static final int SCORPION_BONES = 22826;
	private static final int BATWING_DRAKE = 22827;
	private static final int PARASITIC_LEECH = 22828;
	private static final int EMERALD_DRAKE = 22829;
	private static final int GEM_DRAGON = 22830;
	private static final int DRAGON_TRACKER_OF_THE_VALLEY = 22831;
	private static final int DRAGON_SCOUT_OF_THE_VALLEY = 22832;
	private static final int SAND_DRAKE_TRACKER = 22833;
	private static final int DUST_DRAGON_TRACKER = 22834;
	private static final int MAGMA_DRAKE_MOTHER = 22835;
	private static final int MAGMA_DRAKE_HATCHLING = 22836;
	private static final int GEM_DRAGON_HATCHLING = 22837;
	private static final int HOWL = 22859;
	private static final int HUNGRY_PARASITIC_LEECH = 22860;
	private static final int HARD_SCORPION_BONES = 22861;
	private static final int DRAKOS_HUNTER = 22862;
	private static final int[] SPOIL_REACT_MONSTER =
	{
		MESMER_DRAKE,
		DRAKOS_WARRIOR,
		DRAKOS_ASSASSIN,
		DRAKOS_GUARDIAN,
		GIANT_SCORPION_BONES,
		SCORPION_BONES,
		BATWING_DRAKE,
		PARASITIC_LEECH,
		EMERALD_DRAKE,
		GEM_DRAGON,
		DRAGON_TRACKER_OF_THE_VALLEY,
		DRAGON_SCOUT_OF_THE_VALLEY,
		SAND_DRAKE_TRACKER,
		DUST_DRAGON_TRACKER,
		MAGMA_DRAKE_MOTHER,
		MAGMA_DRAKE_HATCHLING,
		GEM_DRAGON_HATCHLING,
		HOWL,
		HUNGRY_PARASITIC_LEECH,
		HARD_SCORPION_BONES,
		DRAKOS_HUNTER,
	};
	
	// Items
	private static final int GREATER_HERB_OF_MANA = 8604;
	private static final int SUPERIOR_HERB_OF_MANA = 8605;
	
	// Skills
	private static final SkillHolder MORALE_BOOST1 = new SkillHolder(6885, 1);
	private static final SkillHolder MORALE_BOOST2 = new SkillHolder(6885, 2);
	private static final SkillHolder MORALE_BOOST3 = new SkillHolder(6885, 3);
	
	// Misc
	private static final int MIN_DISTANCE = 1500;
	private static final int MIN_MEMBERS = 3;
	private static final int MIN_LEVEL = 80;
	private static final int CLASS_LEVEL = 3;
	private static final EnumMap<PlayerClass, Double> CLASS_POINTS = new EnumMap<>(PlayerClass.class);
	static
	{
		CLASS_POINTS.put(PlayerClass.ADVENTURER, 0.2);
		CLASS_POINTS.put(PlayerClass.ARCANA_LORD, 1.5);
		CLASS_POINTS.put(PlayerClass.ARCHMAGE, 0.3);
		CLASS_POINTS.put(PlayerClass.CARDINAL, -0.6);
		CLASS_POINTS.put(PlayerClass.DOMINATOR, 0.2);
		CLASS_POINTS.put(PlayerClass.DOOMBRINGER, 0.2);
		CLASS_POINTS.put(PlayerClass.DOOMCRYER, 0.1);
		CLASS_POINTS.put(PlayerClass.DREADNOUGHT, 0.7);
		CLASS_POINTS.put(PlayerClass.DUELIST, 0.2);
		CLASS_POINTS.put(PlayerClass.ELEMENTAL_MASTER, 1.4);
		CLASS_POINTS.put(PlayerClass.EVA_SAINT, -0.6);
		CLASS_POINTS.put(PlayerClass.EVA_TEMPLAR, 0.8);
		CLASS_POINTS.put(PlayerClass.FEMALE_SOUL_HOUND, 0.4);
		CLASS_POINTS.put(PlayerClass.FORTUNE_SEEKER, 0.9);
		CLASS_POINTS.put(PlayerClass.GHOST_HUNTER, 0.2);
		CLASS_POINTS.put(PlayerClass.GHOST_SENTINEL, 0.2);
		CLASS_POINTS.put(PlayerClass.GRAND_KHAVATARI, 0.2);
		CLASS_POINTS.put(PlayerClass.HELL_KNIGHT, 0.6);
		CLASS_POINTS.put(PlayerClass.HIEROPHANT, 0.0);
		CLASS_POINTS.put(PlayerClass.JUDICATOR, 0.1);
		CLASS_POINTS.put(PlayerClass.MOONLIGHT_SENTINEL, 0.2);
		CLASS_POINTS.put(PlayerClass.MAESTRO, 0.7);
		CLASS_POINTS.put(PlayerClass.MALE_SOUL_HOUND, 0.4);
		CLASS_POINTS.put(PlayerClass.MYSTIC_MUSE, 0.3);
		CLASS_POINTS.put(PlayerClass.PHOENIX_KNIGHT, 0.6);
		CLASS_POINTS.put(PlayerClass.SAGITTARIUS, 0.2);
		CLASS_POINTS.put(PlayerClass.SHILLIEN_SAINT, -0.6);
		CLASS_POINTS.put(PlayerClass.SHILLIEN_TEMPLAR, 0.8);
		CLASS_POINTS.put(PlayerClass.SOULTAKER, 0.3);
		CLASS_POINTS.put(PlayerClass.SPECTRAL_DANCER, 0.4);
		CLASS_POINTS.put(PlayerClass.SPECTRAL_MASTER, 1.4);
		CLASS_POINTS.put(PlayerClass.STORM_SCREAMER, 0.3);
		CLASS_POINTS.put(PlayerClass.SWORD_MUSE, 0.4);
		CLASS_POINTS.put(PlayerClass.TITAN, 0.3);
		CLASS_POINTS.put(PlayerClass.TRICKSTER, 0.5);
		CLASS_POINTS.put(PlayerClass.WIND_RIDER, 0.2);
	}
	
	/**
	 * Private constructor for the {@code ValleyMoraleBoost} class.<br>
	 * This constructor initializes the script by registering the spoil-flagged monster NPC IDs.<br>
	 * It sets up kill and spawn triggers for these entities.
	 */
	private ValleyMoraleBoost()
	{
		addKillId(SPOIL_REACT_MONSTER);
	}
	
	/**
	 * This method is called when a spoil-flagged {@code Npc} is killed by a {@code Player}.<br>
	 * It handles the herb reward and party morale boost.
	 * @param npc The {@code Npc} that was defeated.
	 * @param killer The {@code Player} who dealt the killing blow.
	 * @param isSummon Indicates if the killed entity was a summon.
	 */
	@Override
	public void onKill(Npc npc, Player killer, boolean isSummon)
	{
		if (npc.asAttackable().isSpoiled())
		{
			npc.dropItem(killer, getRandom(GREATER_HERB_OF_MANA, SUPERIOR_HERB_OF_MANA), 1);
			manageMoraleBoost(killer, npc);
		}
	}
	
	/**
	 * Calculates and applies a morale boost to party members.<br>
	 * This method checks if the {@code Player} is in a valid party near an {@code Npc}.<br>
	 * It determines the boost level based on the number of qualified nearby members.<br>
	 * Finally, it applies the corresponding skill effect to all eligible members.
	 * @param player The {@code Player} who triggers the logic.
	 * @param npc The {@code Npc} used to calculate distance for the boost.
	 */
	private void manageMoraleBoost(Player player, Npc npc)
	{
		final Party party = player.getParty();
		if ((party == null) || (party.getMemberCount() < MIN_MEMBERS))
		{
			return;
		}
		
		double points = 0;
		int moraleBoostLv = 0;
		for (Player member : party.getMembers())
		{
			if ((member.getLevel() >= MIN_LEVEL) && (member.getPlayerClass().level() >= CLASS_LEVEL) && (npc.calculateDistance3D(member) < MIN_DISTANCE))
			{
				final Double classPoints = CLASS_POINTS.get(member.getPlayerClass());
				if (classPoints != null)
				{
					points += classPoints;
				}
			}
		}
		
		if (points >= 3)
		{
			moraleBoostLv = 3;
		}
		else if (points >= 2)
		{
			moraleBoostLv = 2;
		}
		else if (points >= 1)
		{
			moraleBoostLv = 1;
		}
		
		for (Player member : party.getMembers())
		{
			if (npc.calculateDistance3D(member) < MIN_DISTANCE)
			{
				switch (moraleBoostLv)
				{
					case 1:
					{
						MORALE_BOOST1.getSkill().applyEffects(member, member);
						break;
					}
					case 2:
					{
						MORALE_BOOST2.getSkill().applyEffects(member, member);
						break;
					}
					case 3:
					{
						MORALE_BOOST3.getSkill().applyEffects(member, member);
						break;
					}
				}
			}
		}
	}
	
	/**
	 * This is the main entry point for the {@code ValleyMoraleBoost} class.<br>
	 * It initializes a new instance of the {@code ValleyMoraleBoost} script.
	 * @param args Command line arguments passed to the application.
	 */
	public static void main(String[] args)
	{
		new ValleyMoraleBoost();
	}
}
