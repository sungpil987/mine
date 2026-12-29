package io.github.sungpil987.minerpg.player;

import net.minecraft.nbt.CompoundTag;
import io.github.sungpil987.minerpg.combat.CombatMath;
import io.github.sungpil987.minerpg.network.GrowthSnapshot;
import io.github.sungpil987.minerpg.network.GrowthRequest;
import io.github.sungpil987.minerpg.equipment.GearRarity;
import io.github.sungpil987.minerpg.equipment.GearData;

/** Executable regression checks, wired into Gradle check without external test dependencies. */
public final class GrowthChecks {
    private static void require(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }

    public static void main(String[] args) {
        require(Progression.levelFor(-1) == 1, "negative XP");
        require(Progression.threshold(2) == 100, "first level");
        for (int level = 2; level <= Progression.MAX_LEVEL; level++) {
            int threshold = Progression.threshold(level);
            require(Progression.levelFor(threshold - 1) == level - 1, "before threshold");
            require(Progression.levelFor(threshold) == level, "at threshold");
        }
        require(Progression.xpRequired(100) == 0, "maximum level");
        PlayerGrowth data = new PlayerGrowth();
        require(data.grantXp(-50) == 0, "reject negative grant");
        require(data.grantXp(99) == 99 && data.level() == 1, "below level up");
        data.grantXp(1);
        require(data.level() == 2 && data.statPoints() == 3 && data.skillPoints() == 1, "level reward");
        PlayerGrowth restored = new PlayerGrowth();
        restored.load(data.save());
        require(restored.save().equals(data.save()), "NBT round trip");
        restored.copyFrom(data);
        restored.copyFrom(data);
        require(restored.statPoints() == 3, "copy is replacement, not addition");
        restored.grantXp(Integer.MAX_VALUE);
        require(restored.level() == 100 && restored.xp() == Progression.maxXp(), "bounded huge grant");
        require(restored.grantXp(100) == 0, "no gain at cap");
        require(restored.statPoints() == 297 && restored.skillPoints() == 99, "multi-level rewards");
        CompoundTag malformed = new CompoundTag();
        malformed.putLong("xp", -999);
        malformed.putInt("stat_points", Integer.MAX_VALUE);
        malformed.putInt("skill_points", -1);
        restored.load(malformed);
        require(restored.xp() == 0 && restored.statPoints() == 0 && restored.skillPoints() == 0, "corrupt bounds");
        CompoundTag future = new CompoundTag();
        future.putInt("schema_version", 99);
        future.putString("future_key", "preserve");
        restored.load(future);
        require(!restored.writable() && restored.grantXp(100) == 0 && restored.save().equals(future), "future schema preservation");
        require(!restored.invest(Stat.STRENGTH, 1), "future schema read-only");
        PlayerGrowth stats = new PlayerGrowth();
        CompoundTag legacy = new CompoundTag();
        legacy.putInt("schema_version", 1);
        legacy.putInt("xp", 100);
        legacy.putInt("stat_points", 3);
        legacy.putInt("skill_points", 1);
        stats.load(legacy);
        require(stats.statPoints() == 3 && stats.stat(Stat.STRENGTH) == 0, "v1 migration");
        require(!stats.invest(Stat.STRENGTH, -1) && !stats.invest(Stat.STRENGTH, 4), "invalid investment");
        require(stats.invest(Stat.STRENGTH, 2) && stats.invest(Stat.VITALITY, 1), "valid investment");
        require(stats.statPoints() == 0 && stats.spentStatPoints() == 3 && !stats.invest(Stat.LUCK, 1), "budget");
        restored.load(stats.save());
        require(restored.save().equals(stats.save()), "v2 round trip");
        restored.copyFrom(stats);
        require(restored.stat(Stat.STRENGTH) == 2 && restored.statPoints() == 0, "v2 clone");
        stats.grantXp(Integer.MAX_VALUE);
        require(stats.invest(Stat.STRENGTH, 98) && !stats.invest(Stat.STRENGTH, 1), "rank cap");
        require(stats.statPoints() + stats.spentStatPoints() == 297, "total earned");
        CompoundTag bad = stats.save();
        CompoundTag badRanks = new CompoundTag();
        for (Stat stat : Stat.values()) badRanks.putLong(stat.id(), Long.MAX_VALUE);
        bad.put("stats", badRanks);
        bad.putInt("stat_points", Integer.MAX_VALUE);
        restored.load(bad);
        require(restored.spentStatPoints() + restored.statPoints() <= 297, "malformed total budget");
        for (Stat stat : Stat.values()) require(restored.stat(stat) <= Stat.MAX_RANK, "malformed rank bound");
        require(Stat.monsterXp(20, 100) == 30 && Stat.monsterXp(20, 0) == 20, "intelligence XP");
        require(Math.abs(Stat.STRENGTH.attackDamage(10) - 1.5) < 0.00001, "strength damage");
        require(Math.abs(Stat.VITALITY.health(10) - 4) < 0.00001, "vitality health");
        require(Math.abs(Stat.DEXTERITY.attackSpeed(10) - 0.2) < 0.00001, "dexterity speed");
        require(Math.abs(Stat.DEXTERITY.movementMultiplier(10) - 0.02) < 0.00001, "dexterity movement");
        require(Math.abs(Stat.SPIRIT.armor(10) - 1) < 0.00001, "spirit armor");
        require(Math.abs(Stat.LUCK.luck(10) - 0.5) < 0.00001, "luck");
        ActivityBudget quota = new ActivityBudget();
        require(quota.consume(Activity.MINING, 100, 8, 10) == 8, "first activity");
        require(quota.consume(Activity.MINING, 101, 8, 10) == 2, "partial cap");
        require(quota.consume(Activity.MINING, 1299, 8, 10) == 0, "window cap");
        require(quota.consume(Activity.FARMING, 1299, 2, 10) == 2, "independent source");
        ActivityBudget savedQuota = new ActivityBudget();
        savedQuota.load(quota.save());
        require(savedQuota.consume(Activity.MINING, 1299, 8, 10) == 0, "persist cap");
        require(savedQuota.consume(Activity.MINING, 1300, 8, 10) == 8, "window reset");
        require(savedQuota.consume(Activity.MINING, 1301, 8, 0) == 0, "disabled cap");
        PlayerGrowth prior = new PlayerGrowth();
        prior.grantXp(100);
        prior.invest(Stat.STRENGTH, 2);
        CompoundTag v2 = prior.save();
        v2.putInt("schema_version", 2);
        v2.remove("activity_budget");
        prior.load(v2);
        require(prior.stat(Stat.STRENGTH) == 2 && prior.statPoints() == 1, "v2 migration");
        require(prior.consumeActivity(Activity.FISHING, 100, 8, 8) == 8, "growth quota");
        PlayerGrowth copy = new PlayerGrowth();
        copy.copyFrom(prior);
        require(copy.consumeActivity(Activity.FISHING, 101, 8, 8) == 0, "quota survives clone");
        PlacedBlocks placed = new PlacedBlocks();
        require(placed.mark(12) && placed.blocked(12) && !placed.mark(12), "placement recorded once");
        PlacedBlocks loaded = new PlacedBlocks();
        loaded.load(placed.save());
        require(loaded.blocked(12) && !loaded.blocked(13), "placement persisted");
        for (int i = 0; i <= PlacedBlocks.LIMIT; i++) loaded.mark(100L + i);
        require(loaded.blocked(-1L) && loaded.save().getBoolean("saturated"), "bounded fail closed");
        PlayerGrowth jobs = new PlayerGrowth();
        require(jobs.job() == Job.NONE && !jobs.chooseJob(Job.WARRIOR), "job level gate");
        jobs.grantXp(Progression.threshold(Job.MIN_LEVEL));
        CompoundTag v3 = jobs.save();
        v3.putInt("schema_version", 3);
        v3.remove("job");
        v3.remove("job_skill_ready_at");
        jobs.load(v3);
        require(jobs.job() == Job.NONE && jobs.level() == Job.MIN_LEVEL, "v3 migration");
        require(!jobs.chooseJob(Job.NONE) && jobs.chooseJob(Job.MAGE), "first job");
        require(!jobs.chooseJob(Job.RANGER), "no class swap");
        require(jobs.startJobSkill(100) && jobs.skillRemaining(101) == 99, "skill cooldown");
        require(!jobs.startJobSkill(199), "no duplicate cast");
        PlayerGrowth jobCopy = new PlayerGrowth();
        jobCopy.copyFrom(jobs);
        require(jobCopy.job() == Job.MAGE && jobCopy.skillRemaining(199) == 1, "job and cooldown survive copy");
        require(jobCopy.startJobSkill(200), "cooldown boundary");
        require(!jobCopy.startJobSkill(-1), "invalid time");
        require(Job.fromId("unknown") == Job.NONE, "unknown class");
        require(Job.WARRIOR.damageMultiplier(true, false, false) == 1.15F, "melee passive");
        require(Job.RANGER.damageMultiplier(false, true, false) == 1.20F, "arrow passive");
        require(Job.MAGE.damageMultiplier(false, false, true) == 1.25F, "magic passive");
        require(Job.MAGE.damageMultiplier(true, false, false) == 1F, "no wrong source bonus");
        require(Job.MAGE.arcaneDamage(100) == 13F && Job.MAGE.arcaneDamage(0) == 5F, "arcane damage");
        require(Job.WARRIOR.arcaneDamage(100) == 0F, "class restriction");
        int[] histogram = new int[GearRarity.values().length];
        for (int roll = 0; roll < GearRarity.TOTAL_WEIGHT; roll++)
            histogram[GearRarity.roll(roll).ordinal()]++;
        for (GearRarity rarity : GearRarity.values())
            require(histogram[rarity.ordinal()] == rarity.weight(), "exact rarity distribution");
        require(GearRarity.roll(0) == GearRarity.COMMON && GearRarity.roll(9999) == GearRarity.TRANSCENDENT, "rarity boundaries");
        boolean invalidRoll = false;
        try { GearRarity.roll(10000); } catch (IllegalArgumentException expected) { invalidRoll = true; }
        require(invalidRoll, "invalid roll rejected");
        CompoundTag gear = new CompoundTag();
        gear.putString("foreign_key", "keep");
        require(GearData.write(gear, GearRarity.RARE), "initial rarity");
        require(!GearData.write(gear, GearRarity.TRANSCENDENT), "no reroll");
        require(GearData.read(gear.copy()) == GearRarity.RARE && gear.getString("foreign_key").equals("keep"), "rarity copy and foreign data");
        CompoundTag futureGear = new CompoundTag();
        CompoundTag unknownGear = new CompoundTag();
        unknownGear.putInt("schema_version", 99);
        unknownGear.putString("rarity", "future");
        futureGear.put(GearData.ROOT, unknownGear);
        CompoundTag before = futureGear.copy();
        require(GearData.read(futureGear) == null && !GearData.write(futureGear, GearRarity.COMMON) && futureGear.equals(before), "future gear data safe");
        require(GearRarity.TRANSCENDENT.meleeBonus() == 3 && GearRarity.COMMON.armorBonus() == 0, "attribute rank");
        GrowthSnapshot snapshot = GrowthSnapshot.capture(jobs, 101);
        require(snapshot.job() == Job.MAGE && snapshot.cooldown() == 99, "snapshot cooldown");
        require(snapshot.level() == Job.MIN_LEVEL && snapshot.ranks().size() == Stat.values().length, "snapshot fields");
        require(new GrowthRequest(GrowthRequest.INVEST, 0).valid(), "valid investment request");
        require(!new GrowthRequest(GrowthRequest.INVEST, 255).valid(), "bad stat index");
        require(!new GrowthRequest(GrowthRequest.CHOOSE, 0).valid(), "no-job request rejected");
        require(!new GrowthRequest(GrowthRequest.CAST, 1).valid(), "cast extra argument");
        require(!new GrowthRequest(99, 0).valid(), "unknown action");
        boolean rejected = false;
        try { new GrowthSnapshot(0, 99, 0, Job.NONE, 0, true, java.util.List.of(0,0,0,0,0,0), 0, 1, 0, 100, 0, 0); }
        catch (IllegalArgumentException expected) { rejected = true; }
        require(rejected, "impossible snapshot rejected");
        PlayerGrowth mana = new PlayerGrowth();
        mana.grantXp(Progression.threshold(Job.MIN_LEVEL));
        require(mana.chooseJob(Job.MAGE) && mana.mana() == 40, "initial mana");
        require(mana.startJobSkill(100) && mana.mana() == 28, "atomic mana spend");
        require(!mana.startJobSkill(101) && mana.mana() == 28, "cooldown no spend");
        require(mana.startJobSkill(200) && mana.startJobSkill(300) && mana.mana() == 4, "resource depletion");
        require(!mana.startJobSkill(400) && mana.skillRemaining(400) == 0 && mana.mana() == 4, "insufficient mana no cooldown");
        PlayerGrowth manaCopy = new PlayerGrowth();
        manaCopy.copyFrom(mana);
        require(manaCopy.mana() == 4 && manaCopy.regenerateMana(8) && manaCopy.mana() == 12, "persist and regen");
        require(manaCopy.startJobSkill(400) && manaCopy.mana() == 0, "exact cost");
        require(manaCopy.regenerateMana(Integer.MAX_VALUE) && manaCopy.mana() == manaCopy.maxMana(), "bounded regen");
        CompoundTag v4 = mana.save();
        v4.putInt("schema_version", 4); v4.remove("mana");
        manaCopy.load(v4);
        require(manaCopy.mana() == manaCopy.maxMana() && manaCopy.job() == Job.MAGE, "v4 migration");
        require(CombatMath.maxMana(100,100) == 340 && CombatMath.manaRegen(100,2) == 12, "resource scaling");
        require(CombatMath.manaRegen(100,0) == 0, "disable regen");
        require(CombatMath.critChance(100,100,500) == 3000, "crit scaling");
        require(CombatMath.critical(499,500) && !CombatMath.critical(500,500) && !CombatMath.critical(-1,500), "crit boundaries");
        require(Math.abs(CombatMath.damage(10,1.2F,true,150)-18) < .0001, "combined damage");
        require(GrowthSnapshot.capture(mana,400).mana() == 4, "mana snapshot");
        GrowthRules fast = new GrowthRules(10, 5, 8, 2), slow = new GrowthRules(1000, 100, 1, 0);
        PlayerGrowth custom = new PlayerGrowth();
        custom.grantXp(10, fast);
        require(custom.level() == 2 && custom.statPoints() == 8 && custom.skillPoints() == 2, "configured reward");
        require(custom.invest(Stat.STRENGTH, 3), "configured investment");
        custom.grantXp(5, fast);
        custom.prepareRules(slow);
        require(custom.levelXp() == 5 && custom.requiredXp() == 15, "lock occupied level");
        custom.grantXp(10, slow);
        require(custom.level() == 3 && custom.requiredXp() == 1200 && custom.statPoints() == 6
            && custom.earnedStats() == 9 && custom.skillPoints() == 2, "new rules only future rewards");
        PlayerGrowth configuredCopy = new PlayerGrowth();
        configuredCopy.copyFrom(custom);
        require(configuredCopy.save().equals(custom.save()) && configuredCopy.stat(Stat.STRENGTH) == 3, "configured roundtrip");
        require(GrowthSnapshot.capture(configuredCopy, 0).level() == 3, "explicit server level");
        CompoundTag oldV5 = mana.save(); oldV5.putInt("schema_version",5);
        configuredCopy.load(oldV5);
        require(configuredCopy.level() == mana.level() && configuredCopy.mana() == mana.mana()
            && configuredCopy.statPoints() == mana.statPoints(), "v5 migration");
        GrowthRules max = new GrowthRules(10000,1000,20,10);
        PlayerGrowth high = new PlayerGrowth();
        high.grantXp(Integer.MAX_VALUE,max);
        require(high.level() == 100 && high.earnedStats() == 1980 && high.earnedSkills() == 990
            && high.xp() <= GrowthRules.MAX_TOTAL_XP, "maximum configured rules");
        require(high.grantXp(1,fast) == 0, "configured cap");
        require(GrowthSnapshot.capture(high,0).statPoints() == 1980, "larger point snapshot");
        for (int[] size : new int[][] {{320,240},{854,480},{260,202},{200,160}}) {
            var layout = io.github.sungpil987.minerpg.client.MenuLayout.fit(size[0],size[1]);
            require(layout.left() >= 0 && layout.top() >= 0 && layout.left()+layout.width() <= size[0]
                && layout.top()+layout.height() <= size[1], "menu within screen");
            if (layout.usable()) {
                require(layout.tabX(4)+layout.tabWidth() <= layout.left()+layout.width()-4, "tabs fit");
                require(layout.bodyTop()+114 <= layout.footerY(), "body fits footer");
            }
        }
        require(!io.github.sungpil987.minerpg.client.MenuLayout.fit(200,160).usable(), "compact fallback");
        var hud=io.github.sungpil987.minerpg.client.HudOptions.DEFAULT;
        require(hud.equals(io.github.sungpil987.minerpg.client.HudOptions.decode(hud.encode())), "HUD settings roundtrip");
        var customHud=hud.with(0,100).with(1,100).with(2,150).with(3,25).toggle(io.github.sungpil987.minerpg.client.HudOptions.XP);
        require(!customHud.has(io.github.sungpil987.minerpg.client.HudOptions.XP) && customHud.height()==hud.height()-17, "HUD field toggle");
        for(int[] size:new int[][]{{320,240},{854,480},{160,100}}){
            var pos=customHud.fit(size[0],size[1]);
            require(pos.x()>=0 && pos.y()>=0 && pos.x()+Math.ceil(164*pos.scale())<=size[0]
                && pos.y()+Math.ceil(customHud.height()*pos.scale())<=size[1],"HUD fits screen");
        }
        require(customHud.with(2,999).scale()==150 && customHud.with(3,-1).opacity()==25,"HUD clamps");
        var brokenPrefs=new java.util.Properties();brokenPrefs.setProperty("scale","broken");
        require(io.github.sungpil987.minerpg.client.HudOptions.decode(brokenPrefs).scale()==100,"HUD malformed fallback");
        var stacks=java.util.List.of(
            new io.github.sungpil987.minerpg.inventory.InventoryPlan.Entry<>("stone A","minecraft:stone",4,0,40,64,true),
            new io.github.sungpil987.minerpg.inventory.InventoryPlan.Entry<>("stone B","minecraft:stone",4,0,40,64,true),
            new io.github.sungpil987.minerpg.inventory.InventoryPlan.Entry<>("enchanted A","minecraft:iron_sword",0,2,1,1,false),
            new io.github.sungpil987.minerpg.inventory.InventoryPlan.Entry<>("enchanted B","minecraft:iron_sword",0,5,1,1,false),
            new io.github.sungpil987.minerpg.inventory.InventoryPlan.Entry<>("custom","mod:stone",4,0,50,64,false));
        var sort=io.github.sungpil987.minerpg.inventory.InventoryPlan.plan(stacks,io.github.sungpil987.minerpg.inventory.InventoryPlan.Mode.CATEGORY);
        require(sort.size()==5 && sort.get(0).value().equals("enchanted A") && sort.get(1).value().equals("enchanted B"),"stable protected stacks");
        require(sort.get(2).count()==64 && sort.get(3).count()==16 && sort.get(4).count()==50,"bounded merge");
        require(sort.stream().mapToInt(e->e.count()).sum()==132 && stacks.get(0).count()==40,"no loss and no input mutation");
        var raritySort=io.github.sungpil987.minerpg.inventory.InventoryPlan.plan(stacks,io.github.sungpil987.minerpg.inventory.InventoryPlan.Mode.RARITY);
        require(raritySort.get(0).rarity()==5,"rarity descending");
        var countSort=io.github.sungpil987.minerpg.inventory.InventoryPlan.plan(stacks,io.github.sungpil987.minerpg.inventory.InventoryPlan.Mode.COUNT);
        require(countSort.get(0).count()==64,"count descending");
        require(new GrowthRequest(GrowthRequest.SORT,3).valid()&&!new GrowthRequest(GrowthRequest.SORT,4).valid(),"sort packet validation");
        CompoundTag lockTag=new CompoundTag();
        lockTag.putString("foreign","keep");
        require(io.github.sungpil987.minerpg.inventory.ItemLockData.set(lockTag,true)
            &&io.github.sungpil987.minerpg.inventory.ItemLockData.locked(lockTag.copy()),"lock persists");
        require(io.github.sungpil987.minerpg.inventory.ItemLockData.set(lockTag,true),"idempotent lock");
        require(io.github.sungpil987.minerpg.inventory.ItemLockData.set(lockTag,false)
            &&!io.github.sungpil987.minerpg.inventory.ItemLockData.locked(lockTag)
            &&lockTag.getString("foreign").equals("keep"),"unlock preserves unrelated NBT");
        CompoundTag futureLock=new CompoundTag(); futureLock.putInt("schema_version",99);
        lockTag.put(io.github.sungpil987.minerpg.inventory.ItemLockData.ROOT,futureLock);
        var beforeLock=lockTag.copy();
        require(io.github.sungpil987.minerpg.inventory.ItemLockData.locked(lockTag)
            &&!io.github.sungpil987.minerpg.inventory.ItemLockData.set(lockTag,false)
            &&lockTag.equals(beforeLock),"future lock fail closed");
        var slots=new java.util.ArrayList<io.github.sungpil987.minerpg.inventory.InventoryPlan.Entry<String>>(java.util.Collections.nCopies(27,null));
        slots.set(5,stacks.get(2));slots.set(20,stacks.get(0));slots.set(25,stacks.get(1));
        var pinned=io.github.sungpil987.minerpg.inventory.InventoryPlan.planSlots(slots,java.util.Set.of(5),io.github.sungpil987.minerpg.inventory.InventoryPlan.Mode.COUNT);
        require(pinned.get(5)==slots.get(5)&&pinned.get(0).count()==64&&pinned.get(1).count()==16&&pinned.get(20)==null,"pinned slot and merge");
        require(pinned.stream().filter(java.util.Objects::nonNull).mapToInt(e->e.count()).sum()==81,"pinned count conservation");
        require(new GrowthRequest(GrowthRequest.LOCK,8).valid()&&!new GrowthRequest(GrowthRequest.UNLOCK,9).valid(),"lock packet bounds");
        require(new GrowthRequest(GrowthRequest.WAREHOUSE,0).valid()&&!new GrowthRequest(GrowthRequest.WAREHOUSE,1).valid(),"warehouse request bounds");
        var row=new io.github.sungpil987.minerpg.storage.WarehouseSnapshot.Row(new net.minecraft.resources.ResourceLocation("minecraft","diamond"),"Gem",32,5,0,false,new net.minecraft.core.BlockPos(1,2,3),4);
        require(row.matches("DIAMOND","다이아몬드",5,0)&&row.matches("다이아몬드","다이아몬드",-1,-1)
            &&!row.matches("Gem","다이아몬드",0,-1),"warehouse search and filter");
        var view=new io.github.sungpil987.minerpg.storage.WarehouseSnapshot(0,1,false,java.util.List.of(row));
        require(view.rows().size()==1&&view.rows().get(0).count()==32,"warehouse immutable view");
        boolean badWarehouse=false;
        try { new io.github.sungpil987.minerpg.storage.WarehouseSnapshot(0,33,false,java.util.List.of(row)); }
        catch(IllegalArgumentException expected){badWarehouse=true;}
        require(badWarehouse,"warehouse limits");
        require(io.github.sungpil987.minerpg.storage.TransferMath.fits(64,30,20,64,true,true),"partial plain merge");
        require(!io.github.sungpil987.minerpg.storage.TransferMath.fits(64,50,20,64,true,true),"reject insufficient capacity");
        require(!io.github.sungpil987.minerpg.storage.TransferMath.fits(8,0,2,64,false,false),"reject protected split");
        require(io.github.sungpil987.minerpg.storage.TransferMath.fits(1,0,1,1,false,false),"whole custom stack");
        require(!io.github.sungpil987.minerpg.storage.TransferMath.fits(1,1,1,64,false,false),"reject custom merge");
        require(new io.github.sungpil987.minerpg.storage.TransferRequest(1,true,31,64).valid()
            &&!new io.github.sungpil987.minerpg.storage.TransferRequest(1,true,32,1).valid()
            &&!new io.github.sungpil987.minerpg.storage.TransferRequest(0,false,0,1).valid(),"transfer bounds");
        require(io.github.sungpil987.minerpg.utility.UtilityMath.protect(100,99)
            &&!io.github.sungpil987.minerpg.utility.UtilityMath.protect(100,98)
            &&!io.github.sungpil987.minerpg.utility.UtilityMath.protect(0,0),"durability boundary");
        require(io.github.sungpil987.minerpg.utility.UtilityMath.hungry(14,14)
            &&!io.github.sungpil987.minerpg.utility.UtilityMath.hungry(15,14)
            &&!io.github.sungpil987.minerpg.utility.UtilityMath.hungry(20,20),"food threshold");
        require(io.github.sungpil987.minerpg.utility.UtilityMath.limit(100)==64
            &&io.github.sungpil987.minerpg.utility.UtilityMath.limit(0)==1,"harvest limit");
        require(new GrowthRequest(GrowthRequest.TOOL,0).valid()
            &&new GrowthRequest(GrowthRequest.TORCH,0).valid()
            &&new GrowthRequest(GrowthRequest.ROUTE_SORT,0).valid()
            &&!new GrowthRequest(GrowthRequest.TOOL,1).valid(),"utility packet validation");
        var travel=new CompoundTag();
        var point=new io.github.sungpil987.minerpg.adventure.TravelData.Point(new net.minecraft.resources.ResourceLocation("minecraft","overworld"),new net.minecraft.core.BlockPos(-42,64,123));
        io.github.sungpil987.minerpg.adventure.TravelData.put(travel,"home",point);
        require(point.equals(io.github.sungpil987.minerpg.adventure.TravelData.get(travel,"home")),"travel point roundtrip");
        travel.getCompound("home").putInt("version",99);
        var beforeTravel=travel.copy();
        io.github.sungpil987.minerpg.adventure.TravelData.put(travel,"home",point);
        require(travel.equals(beforeTravel)&&io.github.sungpil987.minerpg.adventure.TravelData.get(travel,"home")==null,"preserve future travel schema");
        require(!io.github.sungpil987.minerpg.adventure.TravelData.ready(100,101)
            &&io.github.sungpil987.minerpg.adventure.TravelData.ready(101,101),"return cooldown boundary");
        require(io.github.sungpil987.minerpg.adventure.QuestMath.increment(4,5)==5
            &&io.github.sungpil987.minerpg.adventure.QuestMath.increment(Integer.MAX_VALUE,5)==5
            &&io.github.sungpil987.minerpg.adventure.QuestMath.increment(-1,5)==1,"quest progress bounds");
        require(io.github.sungpil987.minerpg.adventure.QuestMath.claimable(5,5,false)
            &&!io.github.sungpil987.minerpg.adventure.QuestMath.claimable(5,5,true)
            &&!io.github.sungpil987.minerpg.adventure.QuestMath.claimable(4,5,false),"quest claim guard");
        require(io.github.sungpil987.minerpg.content.EliteTrait.valid(1)
            &&io.github.sungpil987.minerpg.content.EliteTrait.valid(129)
            &&!io.github.sungpil987.minerpg.content.EliteTrait.valid(0)
            &&!io.github.sungpil987.minerpg.content.EliteTrait.valid(7)
            &&!io.github.sungpil987.minerpg.content.EliteTrait.valid(256),"elite trait mask bounds");
        require(io.github.sungpil987.minerpg.content.EliteTrait.mask(2,5)==36,"elite distinct traits");
        require(new GrowthRequest(GrowthRequest.QUEST_VIEW,0).valid()
            &&new GrowthRequest(GrowthRequest.QUEST_CLAIM,5).valid()
            &&!new GrowthRequest(GrowthRequest.QUEST_CLAIM,6).valid(),"quest packet bounds");
        var questRows=java.util.List.of(new io.github.sungpil987.minerpg.adventure.QuestSnapshot.Row(5,true),
            new io.github.sungpil987.minerpg.adventure.QuestSnapshot.Row(2,false),new io.github.sungpil987.minerpg.adventure.QuestSnapshot.Row(0,false),
            new io.github.sungpil987.minerpg.adventure.QuestSnapshot.Row(3,false),new io.github.sungpil987.minerpg.adventure.QuestSnapshot.Row(0,false),
            new io.github.sungpil987.minerpg.adventure.QuestSnapshot.Row(5,true));
        require(new io.github.sungpil987.minerpg.adventure.QuestSnapshot(true,questRows).rows().size()==6,"quest snapshot size");
        boolean badQuest=false;
        try {new io.github.sungpil987.minerpg.adventure.QuestSnapshot(true,java.util.List.of());}
        catch(IllegalArgumentException expected){badQuest=true;}
        require(badQuest,"reject incomplete quest snapshot");
        var career=new PlayerGrowth();
        require(!career.train(false)&&!career.promote(Promotion.PALADIN),"unselected career");
        career.grantXp(Integer.MAX_VALUE);
        require(career.chooseJob(Job.KNIGHT),"knight choice");
        require(!career.train(true)&&!career.promote(Promotion.PALADIN),"prerequisite gate");
        int beforeSkills=career.skillPoints();
        require(career.train(false)&&career.train(false)&&career.train(true),"skill training");
        require(career.skillPoints()==beforeSkills-3&&career.activeRank()==2&&career.passiveRank()==1,"skill budget");
        require(!career.promote(Promotion.ARCHMAGE)&&career.promote(Promotion.PALADIN)&&!career.promote(Promotion.DARK_KNIGHT),"promotion gate and permanent choice");
        var careerCopy=new PlayerGrowth();careerCopy.copyFrom(career);
        require(careerCopy.promotion()==Promotion.PALADIN&&careerCopy.activeRank()==2&&careerCopy.passiveRank()==1
            &&careerCopy.skillPoints()==beforeSkills-3,"career roundtrip");
        require(GrowthSnapshot.capture(careerCopy,0).promotion()==Promotion.PALADIN,"career snapshot");
        require(careerCopy.train(false)&&careerCopy.train(false)&&careerCopy.train(false)&&!careerCopy.train(false),"rank cap");
        var v6=career.save();v6.putInt("schema_version",6);v6.putString("job","warrior");
        careerCopy.load(v6);
        require(careerCopy.job()==Job.WARRIOR&&careerCopy.promotion()==Promotion.NONE&&careerCopy.activeRank()==0,"schema6 migration");
        require(new GrowthRequest(GrowthRequest.TRAIN,1).valid()&&!new GrowthRequest(GrowthRequest.TRAIN,2).valid()
            &&new GrowthRequest(GrowthRequest.PROMOTE,20).valid()&&!new GrowthRequest(GrowthRequest.PROMOTE,21).valid(),"career request bounds");
        require(java.util.Arrays.stream(Promotion.values()).filter(p->p!=Promotion.NONE).count()==20,"promotion count");
        for(var job:Job.values())if(job!=Job.NONE)require(java.util.Arrays.stream(Promotion.values()).filter(p->p!=Promotion.NONE&&p.job()==job).count()==2,"two promotion paths");
        var upgrade=new io.github.sungpil987.minerpg.equipment.UpgradeData.State(0,0);
        require(upgrade.chance()==100&&upgrade.cost()==1,"initial upgrade");
        upgrade=upgrade.attempt(99);
        require(upgrade.rank()==1&&upgrade.chance()==90&&upgrade.cost()==2,"rank one upgrade");
        upgrade=upgrade.attempt(99);
        require(upgrade.rank()==1&&upgrade.failures()==1&&upgrade.chance()==100,"pity");
        upgrade=upgrade.attempt(99);
        require(upgrade.rank()==2&&upgrade.failures()==0&&upgrade.chance()==80,"pity reset");
        var upgradeTag=new CompoundTag();upgradeTag.putString("foreign","keep");
        require(io.github.sungpil987.minerpg.equipment.UpgradeData.write(upgradeTag,upgrade)
            &&upgrade.equals(io.github.sungpil987.minerpg.equipment.UpgradeData.read(upgradeTag))
            &&upgradeTag.getString("foreign").equals("keep"),"upgrade NBT roundtrip");
        upgradeTag.getCompound("mine_rpg_upgrade").putInt("version",99);
        var beforeUpgrade=upgradeTag.copy();
        require(io.github.sungpil987.minerpg.equipment.UpgradeData.read(upgradeTag)==null
            &&!io.github.sungpil987.minerpg.equipment.UpgradeData.write(upgradeTag,upgrade)&&beforeUpgrade.equals(upgradeTag),"preserve unknown upgrade");
        require(new GrowthRequest(GrowthRequest.UPGRADE,8).valid()&&!new GrowthRequest(GrowthRequest.UPGRADE,9).valid(),"upgrade slot bounds");
        var weaponMana=new PlayerGrowth();
        require(weaponMana.spendMana(8)&&weaponMana.mana()==32&&!weaponMana.spendMana(33)&&weaponMana.mana()==32&&!weaponMana.spendMana(-1),"weapon skill mana atomicity");
        require(Job.values().length==11&&Job.PRIEST.ordinal()==6&&Job.SUMMONER.ordinal()==7,"stable job IDs");
        require(Promotion.LIGHT_GUARDIAN.ordinal()==12&&Promotion.NECROMANCER.ordinal()==13,"stable promotion IDs");
        for(var j:java.util.List.of(Job.SUMMONER,Job.SPIRITUALIST,Job.ALCHEMIST,Job.SPELLBLADE)){
            var g=new PlayerGrowth();g.grantXp(Integer.MAX_VALUE);
            require(g.chooseJob(j)&&g.train(false)&&g.train(false),"new job selection");
            var path=java.util.Arrays.stream(Promotion.values()).filter(v->v.job()==j).findFirst().orElseThrow();
            require(g.promote(path),"new path selection");
            var clone=new PlayerGrowth();clone.copyFrom(g);
            require(clone.job()==j&&clone.promotion()==path,"new career persistence");
        }
        require(new GrowthRequest(GrowthRequest.CHARMS,0).valid()&&!new GrowthRequest(GrowthRequest.CHARMS,1).valid(),"charm request validation");
        var kinds=io.github.sungpil987.minerpg.equipment.CharmKind.values();
        require(kinds.length==10&&io.github.sungpil987.minerpg.equipment.CharmKind.SLOTS==7,"charm count");
        for(var kind:kinds)require(io.github.sungpil987.minerpg.equipment.CharmKind.fits(kind.slot(),kind.ordinal()),"matching charm slot");
        require(!io.github.sungpil987.minerpg.equipment.CharmKind.fits(0,6)&&!io.github.sungpil987.minerpg.equipment.CharmKind.fits(7,0),"reject wrong slot");
        int found=0;for(var kind:kinds)found=io.github.sungpil987.minerpg.equipment.CharmKind.discovered(found,kind);
        require(found==1023,"collection flags");
        require(io.github.sungpil987.minerpg.equipment.CharmKind.STAR_FRAGMENT.ordinal()==8&&io.github.sungpil987.minerpg.equipment.CharmKind.CRYSTAL_AEGIS.ordinal()==9,"stable relic IDs");
        var charmTag=new CompoundTag();require(io.github.sungpil987.minerpg.equipment.CharmData.valid(charmTag),"empty charm schema");
        var futureCharm=new CompoundTag();futureCharm.putInt("version",99);charmTag.put("mine_rpg_charms",futureCharm);
        require(!io.github.sungpil987.minerpg.equipment.CharmData.valid(charmTag),"future charm schema rejected");
        var wallet=new CompoundTag();
        require(io.github.sungpil987.minerpg.economy.Wallet.read(wallet)==0,"new wallet");
        require(io.github.sungpil987.minerpg.economy.Wallet.credit(wallet,120)==120,"earn gold");
        require(!io.github.sungpil987.minerpg.economy.Wallet.debit(wallet,121)&&io.github.sungpil987.minerpg.economy.Wallet.read(wallet)==120,"insufficient gold no mutation");
        require(io.github.sungpil987.minerpg.economy.Wallet.debit(wallet,20)&&io.github.sungpil987.minerpg.economy.Wallet.read(wallet)==100,"debit");
        require(io.github.sungpil987.minerpg.economy.Wallet.credit(wallet,Integer.MAX_VALUE)==29900&&io.github.sungpil987.minerpg.economy.Wallet.read(wallet)==30000,"wallet cap");
        wallet.getCompound("mine_rpg_wallet").putInt("version",99);var oldWallet=wallet.copy();
        require(io.github.sungpil987.minerpg.economy.Wallet.credit(wallet,5)==0&&!io.github.sungpil987.minerpg.economy.Wallet.debit(wallet,1)&&oldWallet.equals(wallet),"future wallet preserved");
        for(int cat=0;cat<3;cat++)for(int roll=0;roll<9;roll++){
            var affix=io.github.sungpil987.minerpg.equipment.AffixData.roll(cat,roll);
            require(affix.kind().category==cat&&affix.rank()==roll%3+1,"affix category and rank");
            var tag=new CompoundTag();tag.putString("foreign","keep");
            require(io.github.sungpil987.minerpg.equipment.AffixData.write(tag,affix)&&affix.equals(io.github.sungpil987.minerpg.equipment.AffixData.read(tag))&&tag.getString("foreign").equals("keep"),"affix roundtrip");
        }
        require(io.github.sungpil987.minerpg.equipment.AffixData.cost(0)==15&&io.github.sungpil987.minerpg.equipment.AffixData.cost(6)==45,"rarity price");
        require(io.github.sungpil987.minerpg.equipment.AffixData.salvage(0,0)==1&&io.github.sungpil987.minerpg.equipment.AffixData.salvage(6,5)==6,"salvage bounds");
        require(SecondarySkills.remaining(100,340)==240&&SecondarySkills.remaining(340,340)==0,"secondary cooldown");
        require(new GrowthRequest(GrowthRequest.MARKET,0).valid()&&!new GrowthRequest(GrowthRequest.MARKET,1).valid()
            &&new GrowthRequest(GrowthRequest.SECONDARY,0).valid()&&!new GrowthRequest(GrowthRequest.SECONDARY,1).valid(),"new request bounds");
        var forestReturn=new CompoundTag();
        var forestPoint=new io.github.sungpil987.minerpg.adventure.TravelData.Point(new net.minecraft.resources.ResourceLocation("minecraft","overworld"),new net.minecraft.core.BlockPos(4,70,-8));
        io.github.sungpil987.minerpg.adventure.TravelData.put(forestReturn,"mine_rpg_spirit_return",forestPoint);
        require(forestPoint.equals(io.github.sungpil987.minerpg.adventure.TravelData.get(forestReturn,"mine_rpg_spirit_return")),"spirit return persistence");
        var kingdomPoint=new io.github.sungpil987.minerpg.adventure.TravelData.Point(new net.minecraft.resources.ResourceLocation("minecraft","overworld"),new net.minecraft.core.BlockPos(-40,80,23));
        io.github.sungpil987.minerpg.adventure.TravelData.put(forestReturn,"mine_rpg_kingdom_return",kingdomPoint);
        require(kingdomPoint.equals(io.github.sungpil987.minerpg.adventure.TravelData.get(forestReturn,"mine_rpg_kingdom_return"))&&forestPoint.equals(io.github.sungpil987.minerpg.adventure.TravelData.get(forestReturn,"mine_rpg_spirit_return")),"independent return positions");
        var abyssPoint=new io.github.sungpil987.minerpg.adventure.TravelData.Point(new net.minecraft.resources.ResourceLocation("minecraft","overworld"),new net.minecraft.core.BlockPos(19,63,77));
        io.github.sungpil987.minerpg.adventure.TravelData.put(forestReturn,"mine_rpg_abyss_return",abyssPoint);
        require(abyssPoint.equals(io.github.sungpil987.minerpg.adventure.TravelData.get(forestReturn,"mine_rpg_abyss_return"))&&kingdomPoint.equals(io.github.sungpil987.minerpg.adventure.TravelData.get(forestReturn,"mine_rpg_kingdom_return"))&&forestPoint.equals(io.github.sungpil987.minerpg.adventure.TravelData.get(forestReturn,"mine_rpg_spirit_return")),"three independent return positions");
        System.out.println("Mine RPG growth, adventure, market and three-realm travel checks passed");
    }
}
