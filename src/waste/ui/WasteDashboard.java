package waste.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.util.Locale;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import waste.controller.WasteController;
import waste.controller.WasteResult;
import waste.exception.InvalidWasteException;

/** Desktop view. The controller performs all batch validation and processing. */
public class WasteDashboard extends JPanel {
    private static final String REPO = "https://github.com/skvikat7-sudo/Smart-waste-Management-";
    private static final Color INK = new Color(0x102644), BLUE = new Color(0x005ac6);
    private static final String[] TYPES = {"Biodegradable","Recyclable","Electronic"};
    private final JTextField batch = field("101","Batch ID"), weight = field("100","Weight in kg");
    private final JButton process = new Button("Process batch", true);
    private final JButton repo = new Button("GitHub",false);
    private final JToggleButton[] types = new JToggleButton[3];
    private final JLabel message = new JLabel("",SwingConstants.CENTER);
    private BufferedImage scene, panel, orb, link;
    private int category=1, left, top, cx, cy;
    private WasteResult result;
    private String error;
    private double fill, target;
    private float light=.3f;
    private final Timer timer=new Timer(30,e->{
        fill+=(target-fill)*.16;
        if(Math.abs(fill-target)<.001) fill=target;
        light=(float)(.5+.42*Math.sin(System.nanoTime()/1.8e9));
        if(isShowing()) repaint();
    });

    public WasteDashboard(){
        setLayout(null);
        setPreferredSize(new Dimension(1080,680));
        add(batch); add(weight); add(process); add(repo); add(message);
        message.setFont(font(13,true));
        message.setForeground(new Color(0x912232));
        ButtonGroup group=new ButtonGroup();
        for(int i=0;i<types.length;i++){
            final int index=i;
            types[i]=new JToggleButton(TYPES[i]){
                protected void paintComponent(Graphics raw){
                    Graphics2D g=Glass.smooth(raw);
                    g.setColor(isSelected()?new Color(255,255,255,230):
                        new Color(255,255,255,getModel().isRollover()?125:50));
                    g.fillRoundRect(0,0,getWidth(),getHeight(),26,26);
                    if(hasFocus()){g.setColor(BLUE);g.drawRoundRect(1,1,getWidth()-3,getHeight()-3,25,25);}
                    g.dispose();
                    super.paintComponent(raw);
                }
            };
            JToggleButton tab=types[i];
            tab.setContentAreaFilled(false); tab.setBorderPainted(false); tab.setFocusPainted(false);
            tab.setRolloverEnabled(true); tab.setMargin(new Insets(0,0,0,0));tab.setFont(font(13,true));
            tab.setForeground(INK);tab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            tab.addActionListener(e->{category=index;clear();});
            group.add(tab);add(tab);
        }
        types[category].setSelected(true);
        DocumentListener changed=new DocumentListener(){
            public void insertUpdate(DocumentEvent e){clear();}
            public void removeUpdate(DocumentEvent e){clear();}
            public void changedUpdate(DocumentEvent e){clear();}
        };
        for(JTextField field:new JTextField[]{batch,weight}){
            field.getDocument().addDocumentListener(changed);
            field.addActionListener(e->processBatch());
        }
        process.addActionListener(e->processBatch());
        repo.setToolTipText(REPO);
        repo.addActionListener(e->{
            try{Desktop.getDesktop().browse(URI.create(REPO));}
            catch(Exception ex){JOptionPane.showInputDialog(this,"Copy the repository address",REPO);}
        });
        processBatch();
    }

    public void addNotify(){super.addNotify();timer.start();}
    public void removeNotify(){timer.stop();super.removeNotify();}

    private void clear(){
        result=null; error=null; message.setText(""); target=fill=0; repaint();
    }

    private void processBatch(){
        clear();
        try{
            int id=Integer.parseInt(batch.getText().trim());
            double kg=Double.parseDouble(weight.getText().trim());
            result=WasteController.process(id,TYPES[category],kg);
            target=result.getRecoverable()/kg;
            if(!isShowing()) fill=target;
        }catch(InvalidWasteException ex){error=ex.getMessage();}
        catch(NumberFormatException ex){error="Enter a valid batch ID and weight.";}
        if(error!=null) message.setText("Correct the input and try again.");
        repaint();
    }

    private static Font font(int size,boolean bold){
        return new Font("SansSerif",bold?Font.BOLD:Font.PLAIN,size);
    }

    private static JTextField field(String value,String name){
        JTextField f=new JTextField(value){
            protected void paintComponent(Graphics raw){
                Graphics2D g=Glass.smooth(raw);
                g.setPaint(new GradientPaint(0,0,new Color(230,244,255,180),0,getHeight(),new Color(255,255,255,195)));
                g.fillRoundRect(0,0,getWidth(),getHeight(),28,28);
                g.setColor(hasFocus()?BLUE:new Color(255,255,255,225));
                g.setStroke(new BasicStroke(1.8f));g.drawRoundRect(1,1,getWidth()-3,getHeight()-3,27,27);
                g.dispose();super.paintComponent(raw);
            }
        };
        f.setOpaque(false); f.setFont(font(21,false)); f.setForeground(INK);
        f.setBorder(BorderFactory.createEmptyBorder(0,14,0,12));
        f.getAccessibleContext().setAccessibleName(name);
        return f;
    }

    private class Button extends JButton {
        private final boolean primary;
        Button(String name,boolean primary){
            super(name); this.primary=primary;
            setFont(font(primary?17:14,true));setForeground(Color.WHITE);
            setContentAreaFilled(false);setBorderPainted(false);setFocusPainted(false);
            setRolloverEnabled(true);setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        protected void paintComponent(Graphics raw){
            Graphics2D g=Glass.smooth(raw);
            int w=getWidth(),h=getHeight();
            if(!primary && link!=null)g.drawImage(link,0,0,null);
            g.setPaint(primary?new GradientPaint(0,0,new Color(0x1486f4),0,h,new Color(0x0044aa)):
                    new Color(4,34,80,100));
            g.fillRoundRect(0,0,w,h,h,h);
            if(getModel().isPressed() || getModel().isRollover()){
                g.setColor(getModel().isPressed()?new Color(0,0,0,55):new Color(255,255,255,34));
                g.fillRoundRect(0,0,w,h,h,h);
            }
            Glass.rim(g,w,h,h/2,light);
            if(hasFocus()){g.setColor(Color.WHITE);g.setStroke(new BasicStroke(1));g.drawRoundRect(4,4,w-9,h-9,h-9,h-9);}
            g.dispose();super.paintComponent(raw);
        }
    }
    public void doLayout(){
        left=(getWidth()-960)/2; top=(getHeight()-448)/2+8;
        cx=left+724;cy=top+126;
        batch.setBounds(left+32,top+125,152,53);
        weight.setBounds(left+198,top+125,206,53);
        int x=left+32;
        for(int i=0;i<3;i++){
            int width=i==0?134:114;
            types[i].setBounds(x,top+236,width,48); x+=width+5;
        }
        process.setBounds(left+32,top+334,372,56);
        message.setBounds(left+8,top+394,420,38);
        repo.setBounds(left+842,top-90,118,42);
    }

    private void centered(Graphics2D g,String s,int y,int size,boolean bold){
        g.setFont(font(size,bold));
        int x=cx-g.getFontMetrics().stringWidth(s)/2;
        g.setColor(new Color(0,26,55,95));g.drawString(s,x,y+2);
        g.setColor(Color.WHITE);g.drawString(s,x,y);
    }

    protected void paintChildren(Graphics raw){
        Graphics2D g=Glass.smooth(raw);
        super.paintChildren(g);
        g.dispose();
    }

    protected void paintComponent(Graphics raw){
        int w=getWidth(),h=getHeight();
        if(scene==null || scene.getWidth()!=w || scene.getHeight()!=h){
            scene=Glass.landscape(w,h);
            panel=Glass.lens(scene,left,top,436,448,41,14);
            orb=Glass.lens(scene,cx-122,cy-122,244,244,122,3);
            link=Glass.lens(scene,repo.getX(),repo.getY(),118,42,21,5);
        }
        Graphics2D g=Glass.smooth(raw);
        g.drawImage(scene,0,0,null);
        g.setPaint(new GradientPaint(0,cy+55,new Color(2,33,61,0),0,cy+195,new Color(2,27,53,151)));
        g.fillRect(0,cy+55,w,h);
        g.setColor(Color.WHITE);
        g.setFont(font(24,true));g.drawString("Smart Waste Segregation",left,top-61);
        g.setFont(font(13,false));
        g.drawString("S.K. Vikat   /   1DB25CS139          Pavithra S   /   1DB25CS118",left,top+504);
        String course="B25CS35    /    Problem 19";
        g.drawString(course,left+960-g.getFontMetrics().stringWidth(course),top+504);
        Graphics2D p=(Graphics2D)g.create();
        p.translate(left,top);
        for(int n=1;n<=22;n++){
            p.setColor(new Color(0,25,59,4));
            p.fillRoundRect(-n,9-n,436+2*n,448+2*n,82+2*n,82+2*n);
        }
        p.drawImage(panel,0,0,null);
        p.setPaint(new GradientPaint(0,0,new Color(247,251,255,135),0,448,new Color(222,245,255,162)));
        p.fillRoundRect(0,0,436,448,82,82);
        Glass.rim(p,436,448,41,light);
        p.setColor(INK);p.setFont(font(31,true));p.drawString("Waste batch",32,61);
        p.setFont(font(15,true));
        p.drawString("Batch ID",32,113);p.drawString("Weight (kg)",198,113);
        p.drawString("Waste category",32,224);
        p.setFont(font(13,false));p.drawString("Enter a weight above 0 kg and up to 1,000 kg.",33,311);
        p.dispose();
        drawGauge(g);
        if(result!=null){
            centered(g,result.getMethod(),cy+182,31,true);
            centered(g,"Processing method",cy+206,14,false);
            g.setColor(new Color(255,255,255,103));
            g.drawLine(cx-190,cy+227,cx+190,cy+227);
            g.drawLine(cx,cy+245,cx,cy+297);
            for(int i=0;i<2;i++){
                Graphics2D part=(Graphics2D)g.create();
                part.translate(i==0?-102:102,0);
                double kg=i==0?result.getRecoverable():result.getResidual();
                centered(part,String.format(Locale.ROOT,"%.2f kg",kg),cy+267,25,true);
                centered(part,i==0?"Recoverable":"Residual",cy+293,15,false);
                part.dispose();
            }
        }else{
            centered(g,error==null?"Ready to process":"Invalid batch",cy+185,30,true);
            centered(g,error==null?"Select a category and press Process batch.":"InvalidWasteException",cy+224,17,true);
            if(error!=null) centered(g,error,cy+256,16,false);
        }
        g.dispose();
    }

    private void drawGauge(Graphics2D g){
        Graphics2D a=(Graphics2D)g.create();
        a.translate(cx-122,cy-122);
        a.drawImage(orb,0,0,null);
        a.setColor(error==null?new Color(2,37,82,107):new Color(154,26,54,184));
        a.fillOval(0,0,244,244);
        if(result!=null){
            Shape before=a.getClip();
            a.clip(new Ellipse2D.Double(1,1,242,242));
            double y=244*(1-fill),swell=10*(light-.5);
            Path2D water=new Path2D.Double();
            water.moveTo(0,y);water.curveTo(76,y+18+swell,162,y-18-swell,244,y);
            water.lineTo(244,245);water.lineTo(0,245);water.closePath();
            a.setPaint(new GradientPaint(0,(int)y,new Color(0,176,227,168),0,244,new Color(0,42,155,199)));
            a.fill(water);a.setColor(new Color(201,255,255,205));a.setStroke(new BasicStroke(2));a.draw(water);
            a.setClip(before);
        }
        Glass.rim(a,244,244,122,light);
        a.setPaint(new GradientPaint(0,5,new Color(255,255,255,175),0,68,new Color(255,255,255,0)));
        a.fillOval(49,9,146,77);
        a.setColor(new Color(255,255,255,145));a.setStroke(new BasicStroke(3));
        a.drawArc(8,8,228,228,212,83);
        a.dispose();
        centered(g,result!=null?Math.round(target*100)+"%":error==null?"—":"!",cy+12,61,true);
        centered(g,result==null?(error==null?"Awaiting batch":"Check input"):"Recovery rate",cy+43,15,true);
    }

    public static void showWindow(){
        JFrame frame=new JFrame("Smart Waste Segregation System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new WasteDashboard());
        frame.pack();frame.setMinimumSize(new Dimension(1000,655));
        frame.setLocationRelativeTo(null);frame.setVisible(true);
    }
}
