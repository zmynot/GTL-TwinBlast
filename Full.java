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
public class Full {
 int count=0,t=0;
 public Full(){
  MinecraftForge.EVENT_BUS.addListener(this::client);
  MinecraftForge.EVENT_BUS.addListener(this::server);
 }
 void client(TickEvent.ClientTickEvent e){
  var mc=Minecraft.m_91087_();
  if(mc.f_91080_ instanceof TitleScreen && ++count==120){ System.out.println("CHECK screen="+mc.f_91080_);
   System.out.println("CHECK create");
   mc.m_231466_().m_233157_("Test"+System.currentTimeMillis(),new LevelSettings("Lab",GameType.CREATIVE,false,Difficulty.PEACEFUL,true,new GameRules(),WorldDataConfiguration.f_244649_),new WorldOptions(123L,false,false),WorldPresets::m_246552_);
  }
 }
 int test;
 BlockPos at(int x,int y,int z){return new BlockPos(5+x,160+test*6+y,5+z);}
 void server(TickEvent.ServerTickEvent e){
  if(e.phase!=TickEvent.Phase.END)return;
  t++;
  if(t!=5 && t<60)return;
  for(test=0;test<5;test++)run(e);
 }
 void run(TickEvent.ServerTickEvent e){
  var w=e.getServer().m_129783_();
  try {
   if(t==5){
    w.m_8602_(0,0,true);
    System.out.println("CHECK recipe "+w.m_7465_().m_44043_(new ResourceLocation("twinblast:twin_blast_furnace")));
    String[][] rows={{"IJSKO","EXXXE","IJAXX"},{"CCCCC","C C C","CCCCC"},{"CCCCC","C C C","CCCCC"},{"HHHHH","HMFMH","HHHHH"}};
    for(int y=0;y<4;y++)for(int z=0;z<3;z++)for(int x=0;x<5;x++){
     var b=switch(rows[y][z].charAt(x)){
       case 'J' -> FLUID_IMPORT_HATCH[4].getBlock();
       case 'K' -> FLUID_EXPORT_HATCH[4].getBlock();
       case 'A' -> MAINTENANCE_HATCH.getBlock();
       case 'S' -> ForgeRegistries.BLOCKS.getValue(new ResourceLocation("twinblast:twin_blast_furnace"));
       case 'C' -> (test==3?GTBlocks.COIL_KANTHAL:test==4?GTBlocks.COIL_NICHROME:GTBlocks.COIL_CUPRONICKEL).get();
       case 'M' -> MUFFLER_HATCH[2].getBlock();
       case 'I' -> (test==1?DUAL_IMPORT_HATCH[6]:ITEM_IMPORT_BUS[1]).getBlock();
       case 'O' -> ITEM_EXPORT_BUS[4].getBlock();
       case 'F' -> FLUID_IMPORT_HATCH[2].getBlock();
       case 'E' -> ENERGY_INPUT_HATCH[new int[]{1,2,3,3,3}[test]].getBlock();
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
   var f=(CoilWorkableElectricMultiblockMachine)MetaMachine.getMachine(w,at(2,0,0));
   var power=f.getEnergyContainer();
   power.changeEnergy(2048);
   if(t==60){
    for(var part:f.getParts())if(part instanceof com.gregtechceu.gtceu.api.machine.feature.multiblock.IMaintenanceMachine maint)maint.setMaintenanceProblems(com.gregtechceu.gtceu.api.machine.feature.multiblock.IMaintenanceMachine.NO_PROBLEMS);
    for(var a:MetaMachine.getMachine(w,at(2,3,1)).getTraits())if(a instanceof NotifiableFluidTank h && h.getTanks()>0)h.setFluidInTank(0,GTMaterials.Oxygen.getFluid(8000));
    for(var a:MetaMachine.getMachine(w,at(0,0,0)).getTraits())if(a instanceof NotifiableItemStackHandler h && h.getSlots()>1)h.setStackInSlot(0,new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("gtceu:aluminium_dust")),64));
   }
   if(t==60)for(var r:w.m_7465_().m_44013_(GTRecipeTypes.BLAST_RECIPES))if(r.id.toString().contains("aluminium")||r.inputs.toString().contains("aluminium"))System.out.println("RECIPE "+r.id+" eu="+RecipeHelper.getInputEUt(r)+" time="+r.duration+" items="+r.inputs);
   var bus=(com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine)MetaMachine.getMachine(w,at(0,0,0));
   var gas=(com.gregtechceu.gtceu.common.machine.multiblock.part.FluidHatchPartMachine)MetaMachine.getMachine(w,at(1,0,0));
   if(t==90)bus.getCircuitInventory().setStackInSlot(0,com.gregtechceu.gtceu.common.item.IntCircuitBehaviour.stack(9));
   if(t==130)bus.getCircuitInventory().setStackInSlot(0,com.gregtechceu.gtceu.common.item.IntCircuitBehaviour.stack(test<3?1:2));
   if(t==180)for(var a:gas.getTraits())if(a instanceof NotifiableFluidTank h && h.getTanks()>0)h.setFluidInTank(0,GTMaterials.Nitrogen.getFluid(32000));
   var other=(com.gregtechceu.gtceu.common.machine.multiblock.part.ItemBusPartMachine)MetaMachine.getMachine(w,at(0,0,2));
   if(t==200 && test<3)other.getCircuitInventory().setStackInSlot(0,com.gregtechceu.gtceu.common.item.IntCircuitBehaviour.stack(2));
   if((t==650 && test<2)||(t==300 && test==2))bus.getCircuitInventory().setStackInSlot(0,ItemStack.f_41583_);
   if(t==100 || t==160 || t==180 || t==240 || t==340 || t==640 || t==680 || t==1040){
    var lines=new java.util.ArrayList<net.minecraft.network.chat.Component>();
    f.getDefinition().getAdditionalDisplay().accept(f,lines);
    System.out.println("UI "+test+" t="+t+" "+lines.stream().map(a->a.getString()).toList());
   }
   if(t%40==0){
    var logic=f.recipeLogic;
    var r=logic.getLastRecipe();
    long left=-1;
    for(var a:gas.getTraits())if(a instanceof NotifiableFluidTank h && h.getTanks()>0)left=h.getFluidInTank(0).getAmount();
    for(var a:MetaMachine.getMachine(w,at(4,0,0)).getTraits())if(a instanceof NotifiableItemStackHandler h && h.getSlots()>0)System.out.println("RUN "+test+" t="+t+" formed="+f.isFormed()+" volts="+power.getInputVoltage()+" state="+logic.getStatus()+" progress="+logic.getProgress()+"/"+logic.getDuration()+" N="+left+" out="+h.getStackInSlot(0)+" "+(r==null?"none":r.id+" x"+r.parallels+" EU="+RecipeHelper.getInputEUt(r)));
   }
  }catch(Throwable ex){ex.printStackTrace();t=-100000;}
 }
}