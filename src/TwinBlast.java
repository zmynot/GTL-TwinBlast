package twinblast;
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.*;
import com.gregtechceu.gtceu.api.machine.multiblock.*;
import com.gregtechceu.gtceu.api.pattern.FactoryBlockPattern;
import com.gregtechceu.gtceu.api.recipe.*;
import com.gregtechceu.gtceu.api.recipe.logic.*;
import com.gregtechceu.gtceu.api.recipe.content.*;
import com.gregtechceu.gtceu.api.recipe.chance.logic.ChanceLogic;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidIngredient;
import com.gregtechceu.gtceu.api.capability.recipe.*;
import com.gregtechceu.gtceu.common.data.*;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import static com.gregtechceu.gtceu.api.pattern.Predicates.*;
import static com.gregtechceu.gtceu.api.machine.multiblock.PartAbility.*;
import java.util.*;
import com.gregtechceu.gtceu.common.item.IntCircuitBehaviour;
import com.lowdragmc.lowdraglib.side.fluid.FluidStack;
import net.minecraft.world.item.ItemStack;
import com.gregtechceu.gtceu.api.pattern.MultiblockShapeInfo;
import static com.gregtechceu.gtceu.common.data.GTMachines.*;
import static net.minecraft.core.Direction.*;

@Mod("twinblast")
public class TwinBlast {
 public TwinBlast(){
   var bus=FMLJavaModLoadingContext.get().getModEventBus();
   Addon.REG.registerEventListeners(bus);
   bus.addGenericListener(MachineDefinition.class,TwinBlast::register);
 }
 static void register(GTCEuAPI.RegisterEvent<net.minecraft.resources.ResourceLocation,MachineDefinition> event){
   Addon.REG.multiblock("twin_blast_furnace",Furnace::new)
    .rotationState(RotationState.NON_Y_AXIS)
    .recipeType(GTRecipeTypes.BLAST_RECIPES)
    .recipeModifier(TwinBlast::modify,true)
    .appearanceBlock(GTBlocks.CASING_INVAR_HEATPROOF)
    .pattern(def -> FactoryBlockPattern.start()
      .aisle("XXXXX","CCCCC","CCCCC","HHHHH")
      .aisle("EXXXE","C C C","C C C","HMFMH")
      .aisle("BXSXB","CCCCC","CCCCC","HHHHH")
      .where('S',controller(blocks(def.getBlock())))
      .where('X',blocks(GTBlocks.CASING_INVAR_HEATPROOF.get()).setMinGlobalLimited(3)
        .or(autoAbilities(true,false,false)).or(abilities(IMPORT_ITEMS,EXPORT_ITEMS,IMPORT_FLUIDS,EXPORT_FLUIDS)).addTooltips(Component.m_237115_("twinblast.extra")))
      .where('H',blocks(GTBlocks.CASING_INVAR_HEATPROOF.get()))
      .where('C',heatingCoils()).where(' ',air())
      .where('E',abilities(INPUT_ENERGY)).where('M',abilities(MUFFLER))
      .where('B',abilities(IMPORT_ITEMS).setMinGlobalLimited(1).or(abilities(EXPORT_ITEMS).setMinGlobalLimited(1)))
      .where('F',abilities(IMPORT_FLUIDS).addTooltips(Component.m_237115_("twinblast.top")))
      .build())
    .additionalDisplay((controller,lines)->showInputs((Furnace)controller.self(),lines))
    .shapeInfos(def -> List.of(preview(def,false),preview(def,true)))
    .workableCasingRenderer(GTCEu.id("block/casings/solid/machine_casing_heatproof"),GTCEu.id("block/multiblock/electric_blast_furnace"))
    .tooltips(Component.m_237115_("twinblast.lanes"),Component.m_237115_("twinblast.gas"),Component.m_237115_("twinblast.cost"),Component.m_237115_("twinblast.top"),Component.m_237115_("twinblast.extra"))
    .register();
 }
 static void showInputs(Furnace f,List<Component> lines){
   if(!f.isFormed())return;
   var table=f.getCapabilitiesProxy();
   var circuits=new TreeSet<Integer>();
   var items=table.get(IO.IN,ItemRecipeCapability.CAP);
   if(items!=null)for(var h:items)for(Object obj:h.getContents())
     if(obj instanceof ItemStack stack && IntCircuitBehaviour.isIntegratedCircuit(stack))
       circuits.add(IntCircuitBehaviour.getCircuitConfiguration(stack));
   var recipe=f.recipeLogic.getLastRecipe();
   lines.add(Component.m_237110_("twinblast.status",circuits.isEmpty()?"—":circuits.toString(),
      recipe==null?0:recipe.parallels,Balance.lanes(f.getCoilTier())));
   var tanks=table.get(IO.IN,FluidRecipeCapability.CAP);
   var names=new LinkedHashMap<String,Long>();
   if(tanks!=null)for(var h:tanks)for(Object obj:h.getContents())
     if(obj instanceof FluidStack fluid && !fluid.isEmpty())
       names.merge(fluid.getDisplayName().getString(),fluid.getAmount(),Long::sum);
   if(names.isEmpty())lines.add(Component.m_237115_("twinblast.empty"));
   names.entrySet().stream().limit(5).forEach(e->lines.add(Component.m_237110_("twinblast.fluid",e.getKey(),e.getValue())));
 }
 static MultiblockShapeInfo preview(MultiblockMachineDefinition def, boolean dual){
   var plan=MultiblockShapeInfo.builder()
     .aisle("HHAHH","CCCCC","CCCCC","HHHHH")
     .aisle("EHHHR","C C C","C C C","HMFMH")
     .aisle(dual?"IHSHO":"IJSKO","CCCCC","CCCCC","HHHHH")
     .where('S',def,SOUTH).where('H',GTBlocks.CASING_INVAR_HEATPROOF)
     .where('C',GTBlocks.COIL_CUPRONICKEL)
     .where('M',MUFFLER_HATCH[2],UP)
     .where('I',dual?DUAL_IMPORT_HATCH[6]:ITEM_IMPORT_BUS[2],SOUTH)
     .where('O',dual?DUAL_EXPORT_HATCH[6]:ITEM_EXPORT_BUS[2],SOUTH)
     .where('J',FLUID_IMPORT_HATCH[2],SOUTH).where('K',FLUID_EXPORT_HATCH[2],SOUTH)
     .where('F',FLUID_IMPORT_HATCH[2],UP)
     .where('E',ENERGY_INPUT_HATCH[2],WEST).where('R',ENERGY_INPUT_HATCH[2],EAST);
   if(com.gregtechceu.gtceu.config.ConfigHolder.INSTANCE.machines.enableMaintenance)
     plan.where('A',MAINTENANCE_HATCH,NORTH);
   else plan.where('A',GTBlocks.CASING_INVAR_HEATPROOF);
   return plan.build();
 }
 static final class Furnace extends CoilWorkableElectricMultiblockMachine {
   @Override public boolean keepSubscribing(){return true;}
   Furnace(IMachineBlockEntity holder){super(holder);}
 }
 static Content guaranteed(Object value){
   int max=ChanceLogic.getMaxChancedValue();
   return new Content(value,max,max,0,null,null);
 }
 static GTRecipe modify(MetaMachine m,GTRecipe input,OCParams params,OCResult result){
   var furnace=(Furnace)m;
   var energy=furnace.getEnergyContainer();
   long limit=energy.getInputVoltage()*energy.getInputAmperage();
   long raw=RecipeHelper.getInputEUt(input);
   if(raw<=0 || raw>limit || input.duration<=0)return null;
   // Use the native EBF checks for voltage and heat. Apply our own OC exactly once.
   if(GTRecipeModifiers.ebfOverclock(m,input.copy(),new OCParams(),new OCResult())==null)return null;
   int hi=Balance.maxByPower(limit,raw,furnace.getCoilTier());
   int lo=0;
   GTRecipe batch=null;
   // Match current handlers with real fluid and circuit requirements. Nonconsumables
   // keep their original count via GT's Content.copy implementation.
   while(lo<hi){
     int mid=lo+(hi-lo+1)/2;
     GTRecipe candidate=input.copy(ContentModifier.multiplier(mid),false);
     if(candidate.matchRecipe(furnace).isSuccess()){
       batch=candidate;
       lo=mid;
     }else hi=mid-1;
   }
   if(batch==null)return null;
   long power=Balance.power(raw,lo);
   long perLane=raw;
   int ticks=input.duration, oc=0;
   while(ticks>=4 && power<=limit/4 && perLane<=furnace.getOverclockVoltage()/4){
     ticks=(int)((ticks+3L)/4);
     power*=4;
     perLane*=4;
     oc++;
   }
   if(ticks>1){
     int fast=Balance.ticks(ticks);
     GTRecipe boosted=batch.copy();
     var key=FluidRecipeCapability.CAP;
     var fluids=new ArrayList<>(boosted.inputs.getOrDefault(key,List.of()));
     fluids.add(guaranteed(FluidIngredient.of(GTMaterials.Oxygen.getFluid(Balance.oxygen(fast)))));
     boosted.inputs.put(key,fluids);
     if(boosted.matchRecipe(furnace).isSuccess()){
       batch=boosted;
       ticks=fast;
     }
   }
   batch.duration=ticks;
   batch.parallels=lo;
   batch.tickInputs.put(EURecipeCapability.CAP,new ArrayList<>(List.of(guaranteed(power))));
   result.init(power,ticks,oc);
   return batch;
 }
}
