import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;
import waste.ui.WasteDashboard;
import waste.controller.WasteResult;

public class DesktopPreview {
    private static final WasteDashboard view=new WasteDashboard();
    private static Object get(String name) throws Exception{
        java.lang.reflect.Field field=WasteDashboard.class.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(view);
    }
    private static void capture(String name,int id,int index,String kg,double expected) throws Exception{
        ((JTextField)get("batch")).setText(Integer.toString(id));
        ((JTextField)get("weight")).setText(kg);
        ((JToggleButton[])get("types"))[index].doClick(0);
        if(get("result")!=null) throw new AssertionError("Stale result");
        ((JButton)get("process")).doClick(0);
        WasteResult result=(WasteResult)get("result");
        if(expected<0){
            if(result!=null || !"Waste weight must be positive.".equals(get("error"))) throw new AssertionError();
        }else if(result==null || result.getRecoverable()!=expected ||
                 result.getResidual()!=Double.parseDouble(kg)-expected)throw new AssertionError();
        BufferedImage image=new BufferedImage(1080,680,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();
        view.printAll(g);g.dispose();
        ImageIO.write(image,"png",new File("previews/"+name+".png"));
        System.out.println(name+" passed");
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{
            try{
                view.setSize(1080,680);view.doLayout();
                capture("Valid_Recyclable",101,1,"100",80);
                capture("Invalid_Weight",101,2,"-10",-1);
                capture("Biodegradable",102,0,"250",150);
                capture("Electronic",103,2,"50",20);
            }catch(Exception e){throw new RuntimeException(e);}
        });
    }
}
