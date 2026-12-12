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
package quests.Q00694_DefenseProtectingMilitaryPower2;

import java.util.Collection;

import org.l2jmobius.gameserver.config.PlayerConfig;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.mechanics.script.Quest;
import org.l2jmobius.gameserver.mechanics.script.QuestFinishType;
import org.l2jmobius.gameserver.mechanics.script.QuestState;
import org.l2jmobius.gameserver.mechanics.script.State;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

/**
 * |Defense| Protecting Military Power - 2 (694)
 * @author Altur
 */
public class Q00694_DefenseProtectingMilitaryPower2 extends Quest
{
	// NPCs
	private static final int KEUCEREUS_MISSION_NPC = 19664;
	private static final int GRACIAN_WOUNDED_SOLDIER = 34311;
	
	// Monsters
	private static final int EMBRYO_RAIDER = 24024;
	private static final int EMBRYO_PASSIONATE_SOLDIER = 24025;
	private static final int EMBRYO_GUARDIAN_CAPTAIN = 24026;
	private static final int EMBRYO_ELITE_CAPTAIN = 24027;
	
	// Items
	private static final int TEMPORARY_BANDAGE = 47727;
	private static final int HIGH_GRADE_KEUCEREUS_DEFENSE_SUPPLY_BOX = 47730;
	
	// Skills
	private static final int TREAT_WOUNDED_SOLDIER = 18729;
	
	// Misc
	private static final int MIN_LEVEL = 100;
	private static final int REQUIRED_COUNT = 5;
	private static final String HEALED_VAR = "healed";
	
	public Q00694_DefenseProtectingMilitaryPower2()
	{
		super(694);
		addStartNpc(KEUCEREUS_MISSION_NPC);
		addTalkId(KEUCEREUS_MISSION_NPC);
		addKillId(EMBRYO_RAIDER, EMBRYO_PASSIONATE_SOLDIER, EMBRYO_GUARDIAN_CAPTAIN, EMBRYO_ELITE_CAPTAIN);
		addSkillSeeId(GRACIAN_WOUNDED_SOLDIER);
		registerQuestItems(TEMPORARY_BANDAGE);
	}
	
	@Override
	public String onTalk(Npc npc, Player player)
	{
		// Retail ships no dialogue for this mission. The Keucereus mission window accepts it on this invisible NPC once the daily is available again and the player is level 100 or above.
		final QuestState qs = getQuestState(player, true);
		if (qs.isCompleted() && qs.isNowAvailable())
		{
			qs.setState(State.CREATED);
		}
		
		if (qs.isCreated() && (player.getLevel() >= MIN_LEVEL))
		{
			qs.startQuest();
		}
		
		return null;
	}
	
	@Override
	public void onKill(Npc npc, Player player, boolean isSummon)
	{
		executeForEachPlayer(player, npc, isSummon, true, false);
	}
	
	@Override
	public void actionForEachPlayer(Player player, Npc npc, boolean isSummon)
	{
		final QuestState qs = getQuestState(player, false);
		if ((qs == null) || !qs.isCond(1) || !player.isInsideRadius3D(npc, PlayerConfig.ALT_PARTY_RANGE))
		{
			return;
		}
		
		// This branch has no retail pack of its own (see datapack/ note); the reused Homunculus/ReturnOfTheQueenAnt/MasterClass source (UserQuestData.txt, quest 694) caps the bandage at 5 in inventory (cond_item [q694_dressing] < 5) before granting another one on a qualifying kill.
		giveItemRandomly(player, npc, TEMPORARY_BANDAGE, 1, REQUIRED_COUNT, 1.0, true);
	}
	
	@Override
	public void onSkillSee(Npc npc, Player caster, Skill skill, Collection<WorldObject> targets, boolean isSummon)
	{
		// Retail has no turn in step.
		// The player picks up the Temporary Bandage from the four Embryo types above and double clicks it while targeting a Gracian Wounded Soldier, which retail binds to the item skill Treat Wounded Soldier.
		// Five successful casts on the NPC close the mission (this branch's own client journal goal 69506 x 5); the memo_state that actually gates completion in UserQuestData.txt (0 -> 2) is never set anywhere in that file or in questdata.txt for this quest, so the five-cast trigger is retail engine logic outside every decoded source, reconstructed here from the client's own goal count.
		// In this branch skill 18729 declares neither targetType nor itemConsumeId, and item 47727 declares neither handler nor an ItemSkills block at all (see datapack/ note, a deeper version of the same gap already shipped for this quest in 08.2_Homunculus/09.2_ReturnOfTheQueenAnt/10.3_MasterClass), so double clicking the item does not yet cast this skill on anyone in this branch. The bandage is taken here by hand to keep the one-per-cast consumption retail's own skilldata.txt describes (item_consume={[q694_dressing];1}) working regardless of that gap.
		if ((skill.getId() != TREAT_WOUNDED_SOLDIER) || !targets.contains(npc))
		{
			return;
		}
		
		final QuestState qs = getQuestState(caster, false);
		if ((qs == null) || !qs.isCond(1) || !hasQuestItems(caster, TEMPORARY_BANDAGE))
		{
			return;
		}
		
		takeItems(caster, TEMPORARY_BANDAGE, 1);
		
		final int healed = qs.getInt(HEALED_VAR) + 1;
		if (healed < REQUIRED_COUNT)
		{
			qs.set(HEALED_VAR, healed);
			return;
		}
		
		addExpAndSp(caster, 7777499796L, 15555000);
		giveItems(caster, HIGH_GRADE_KEUCEREUS_DEFENSE_SUPPLY_BOX, 1);
		qs.exitQuest(QuestFinishType.DAILY, true);
	}
}
