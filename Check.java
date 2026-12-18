package twincheck;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.Difficulty;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import com.gregtechceu.gtceu.api.machine.*;
import com.gregtechceu.gtceu.api.machine.trait.*;
import com.gregtechceu.gtceu.api.machine.multiblock.*;
import com.gregtechceu.gtceu.api.recipe.logic.*;
import com.gregtechceu.gtceu.api.recipe.RecipeHelper;
import com.gregtechceu.gtceu.common.data.*;
import static com.gregtechceu.gtceu.common.data.GTMachines.*;

@Mod("twincheck")
public class Check {
 int count=0,t=0;
 public Check(){
  MinecraftForge.EVENT_BUS.addListener(this::client);
  MinecraftForge.EVENT_BUS.addListener(this::server);
 }
 void client(TickEvent.ClientTickEvent e){
  var mc=Minecraft.m_91087_();
  if(++count==280){ System.out.println("CHECK screen="+mc.f_91080_);
   System.out.println("CHECK create");
   mc.m_231466_().m_233157_("Test"+System.currentTimeMillis(),new LevelSettings("Lab",GameType.CREATIVE,false,Difficulty.PEACEFUL,true,new GameRules(),WorldDataConfiguration.f_244649_),new WorldOptions(123L,false,false),WorldPresets::m_246552_);
  }
 }
 BlockPos at(int x,int y,int z){return new BlockPos(5+x,200+y,5+z);}
 void server(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;
  t++;
  if(t!=5 && t!=60 && t!=150)return;
  var w=e.getServer().m_129783_();
  try {
   if(t==5){
    w.m_8602_(0,0,true);
    System.out.println("CHECK recipe "+w.m_7465_().m_44043_(new ResourceLocation("twinblast:twin_blast_furnace")));
    String[][] rows={{"IJSKO","EXXXE","IJAXX"},{"CCCCC","C C C","CCCCC"},{"CCCCC","C C C","CCCCC"},{"HHHHH","HMFMH","HHHHH"}};
    for(int y=0;y<4;y++)for(int z=0;z<3;z++)for(int x=0;x<5;x++){
     var b=switch(rows[y][z].charAt(x)){
       case 'J' -> FLUID_IMPORT_HATCH[1].getBlock();
       case 'K' -> FLUID_EXPORT_HATCH[4].getBlock();
       case 'A' -> MAINTENANCE_HATCH.getBlock();
       case 'S' -> ForgeRegistries.BLOCKS.getValue(new ResourceLocation("twinblast:twin_blast_furnace"));
       case 'C' -> GTBlocks.COIL_CUPRONICKEL.get();
       case 'M' -> MUFFLER_HATCH[2].getBlock();
       case 'I' -> ITEM_IMPORT_BUS[1].getBlock();
       case 'O' -> ITEM_EXPORT_BUS[4].getBlock();
       case 'F' -> FLUID_IMPORT_HATCH[2].getBlock();
       case 'E' -> ENERGY_INPUT_HATCH[2].getBlock();
       case ' ' -> net.minecraft.world.level.block.Blocks.f_50016_;
       default -> GTBlocks.CASING_INVAR_HEATPROOF.get();
     };
     w.m_46597_(at(x,y,z),b.m_49966_());
    }
    for(int x:new int[]{1,3})MetaMachine.getMachine(w,at(x,3,1)).setFrontFacing(Direction.UP);
    MetaMachine.getMachine(w,at(2,0,0)).setFrontFacing(Direction.NORTH);
    MetaMachine.getMachine(w,at(2,3,1)).setFrontFacing(Direction.UP);
    return;
   }
   System.out.println("CHECK layout="+(t==60?"standard":"dual"));
   var f=(CoilWorkableElectricMultiblockMachine)MetaMachine.getMachine(w,at(2,0,0));
   for(var shape:f.getDefinition().getMatchingShapes()){
     var parts=new java.util.TreeMap<String,Integer>();
     for(var layer:shape.getBlocks())for(var row:layer)for(var cell:row)if(cell!=null)parts.merge(String.valueOf(cell.getBlockState().m_60734_()),1,Integer::sum);
     System.out.println("CHECK preview="+parts);
   }
   System.out.println("CHECK auto="+f.isFormed()+" facing="+f.getFrontFacing());
   if(!f.checkPatternWithLock()){
     var er=f.getMultiblockState().error;
     System.out.println("CHECK mismatch "+er.getPos()+" got "+w.m_8055_(er.getPos())+" want "+er.getCandidates());
   }
   if(!f.isFormed() && f.checkPatternWithLock())f.onStructureFormed();
   System.out.println("CHECK formed="+f.isFormed()+" check="+f.checkPatternWithLock()+" err="+f.getMultiblockState().error+" tier="+f.getCoilTier());
   for(var part:f.getParts())if(part instanceof com.gregtechceu.gtceu.api.machine.feature.multiblock.IMaintenanceMachine maint)maint.setMaintenanceProblems(com.gregtechceu.gtceu.api.machine.feature.multiblock.IMaintenanceMachine.NO_PROBLEMS);
   var iron=ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft:iron_ingot"));
   var gold=ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft:gold_ingot"));
   for(var a:MetaMachine.getMachine(w,at(0,0,0)).getTraits())if(a instanceof NotifiableItemStackHandler h)h.setStackInSlot(0,new ItemStack(iron,4));
   for(int s:new int[]{0,299,300}){
    for(var a:MetaMachine.getMachine(w,at(2,3,1)).getTraits())if(a instanceof NotifiableFluidTank h)h.setFluidInTank(0,GTMaterials.Oxygen.getFluid(s));
    var r=GTRecipeTypes.BLAST_RECIPES.recipeBuilder("twin_test").inputItems(iron,1).outputItems(gold,1).EUt(120).duration(1200).blastFurnaceTemp(1700).buildRawRecipe();
    System.out.println("CHECK tier="+f.getTier()+" power="+f.getEnergyContainer().getInputVoltage()+" x "+f.getEnergyContainer().getInputAmperage()+" oc="+f.getOverclockVoltage()+" match="+r.matchRecipe(f).isSuccess()+" data="+r.data);
    if(s==0){
      for(int temp:new int[]{1700,9000}){
        var low=GTRecipeTypes.BLAST_RECIPES.recipeBuilder("twin_low").inputItems(iron,1).outputItems(gold,1).EUt(30).duration(1200).blastFurnaceTemp(temp).buildRawRecipe();
        var test=f.doModifyRecipe(low,new OCParams(),new OCResult());
        System.out.println("CHECK low temp="+temp+" result="+(test==null?"null":test.duration+" ticks "+RecipeHelper.getInputEUt(test)+" EU/t"));
      }
    }
    for(var part:f.getParts())if(part.modifyRecipe(r.copy())==null)System.out.println("CHECK reject "+part);
    var direct=f.getDefinition().getRecipeModifier().apply(f,r.copy(),new OCParams(),new OCResult());
    System.out.println("CHECK direct="+direct+" EU="+RecipeHelper.getInputEUt(direct)+" contents="+direct.tickInputs);
    var out=f.doModifyRecipe(r,new OCParams(),new OCResult());
    if(out!=null && s==300){
      var in=out.handleRecipeIO(com.gregtechceu.gtceu.api.capability.recipe.IO.IN,f,new java.util.HashMap<>());
      var done=out.handleRecipeIO(com.gregtechceu.gtceu.api.capability.recipe.IO.OUT,f,new java.util.HashMap<>());
      for(var a:MetaMachine.getMachine(w,at(4,0,0)).getTraits())if(a instanceof NotifiableItemStackHandler h && h.getSlots()>0)System.out.println("CHECK io="+in+" "+done+" output="+h.getStackInSlot(0));
      for(var a:MetaMachine.getMachine(w,at(2,3,1)).getTraits())if(a instanceof NotifiableFluidTank h && h.getTanks()>0)System.out.println("CHECK remaining="+h.getFluidInTank(0).getAmount());
    }
    System.out.println("CHECK oxygen="+s+" result="+(out==null?"null":out.duration+" ticks "+out.parallels+" lanes "+RecipeHelper.getInputEUt(out)+" EU/t "+out.inputs));
   }
   if(t==60){
     w.m_46597_(at(0,0,0),DUAL_IMPORT_HATCH[6].defaultBlockState());
     w.m_46597_(at(4,0,0),DUAL_EXPORT_HATCH[7].defaultBlockState());
     w.m_46597_(at(2,3,1),FLUID_IMPORT_HATCH[3].defaultBlockState());
     MetaMachine.getMachine(w,at(2,3,1)).setFrontFacing(Direction.UP);
   }
  }catch(Throwable ex){ex.printStackTrace();}
 }
}
