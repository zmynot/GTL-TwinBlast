import subprocess, pathlib,re
p=pathlib.Path('D:/GTL-TwinBlast/build')
for n in 'common.data.GTMachines common.data.machines.MultiMachines api.recipe.ingredient.FluidIngredient api.recipe.content.Content api.recipe.GTRecipe$ActionResult api.machine.multiblock.CoilWorkableElectricMultiblockMachine api.machine.multiblock.PartAbility api.registry.registrate.MultiblockMachineBuilder api.recipe.RecipeHelper common.data.GTRecipeModifiers api.addon.AddonFinder api.pattern.Predicates api.registry.registrate.GTRegistrate api.machine.multiblock.WorkableElectricMultiblockMachine'.split():
 r=subprocess.run(['javap','-classpath','mods/*','-p','-c','com.gregtechceu.gtceu.'+n],capture_output=True)
 (p/n.split('.')[-1]).write_text(re.sub(r'(?:[\w$]+[./]){2,}','',r.stdout.decode(errors='ignore')))
