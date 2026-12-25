package custom;

import java.util.List;

import org.l2jmobius.commons.threads.ThreadPool;
import org.l2jmobius.gameserver.data.xml.ItemData;
import org.l2jmobius.gameserver.entity.World;
import org.l2jmobius.gameserver.entity.WorldObject;
import org.l2jmobius.gameserver.entity.actor.Npc;
import org.l2jmobius.gameserver.entity.actor.Player;
import org.l2jmobius.gameserver.entity.item.ItemTemplate;
import org.l2jmobius.gameserver.entity.item.holders.ItemSkillHolder;
import org.l2jmobius.gameserver.mechanics.script.Script;
import org.l2jmobius.gameserver.mechanics.skill.Skill;

public class ChristmasTreeBuff extends Script
{
	private static final int TREE_ID = 34278;
	private static final int ITEM_ID = 21711;
	
	private ChristmasTreeBuff()
	{
		// 檢查道具 21711 的技能設定並印在網頁控制台上
		final ItemTemplate item = ItemData.getInstance().getTemplate(ITEM_ID);
		final List<ItemSkillHolder> skills = (item != null) ? item.getAllSkills() : null;
		LOGGER.info("[ChristmasTreeBuff] 腳本已啟動！道具 " + ITEM_ID + " 綁定技能數量: " + (skills != null ? skills.size() : 0));
		if (skills != null)
		{
			for (ItemSkillHolder h : skills)
			{
				LOGGER.info("[ChristmasTreeBuff] -> 偵測到技能 ID: " + h.getSkillId() + " Lv." + h.getSkillLevel());
			}
		}
		
		// 每 5 秒執行一次全域聖誕樹光環檢測（不受重載腳本或活動重生影響）
		ThreadPool.scheduleAtFixedRate(this::applyTreeAura, 5000, 5000);
	}
	
	private void applyTreeAura()
	{
		final ItemTemplate item = ItemData.getInstance().getTemplate(ITEM_ID);
		final List<ItemSkillHolder> skills = (item != null) ? item.getAllSkills() : null;
		
		for (WorldObject obj : World.getInstance().getVisibleObjects())
		{
			if ((obj instanceof Npc) && (obj.getId() == TREE_ID) && !((Npc) obj).isDead())
			{
				final Npc tree = (Npc) obj;
				World.getInstance().forEachVisibleObjectInRange(tree, Player.class, 600, target ->
				{
					if (!target.isDead() && !target.isInCombat() && !target.isFakePlayer())
					{
						// 1. 補滿 HP / MP / CP
						target.setCurrentHp(target.getMaxHp());
						target.setCurrentMp(target.getMaxMp());
						target.setCurrentCp(target.getMaxCp());
						
						// 2. 套用道具 21711 綁定的技能效果
						if (skills != null)
						{
							for (ItemSkillHolder holder : skills)
							{
								final Skill skill = holder.getSkill();
								if ((skill != null) && !target.isAffectedBySkill(skill.getId()))
								{
									skill.applyEffects(target, target);
								}
							}
						}
					}
				});
			}
		}
	}
	
	public static void main(String[] args)
	{
		new ChristmasTreeBuff();
	}
}
