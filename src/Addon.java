package twinblast;
import com.gregtechceu.gtceu.api.addon.*;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
@GTAddon
public class Addon implements IGTAddon {
 public static final GTRegistrate REG=GTRegistrate.create("twinblast");
 public String addonModId(){return "twinblast";}
 public GTRegistrate getRegistrate(){return REG;}
 public void initializeAddon(){}
}