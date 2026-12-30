package waste.ui;

import waste.controller.WasteController;
import waste.controller.WasteResult;
import waste.exception.InvalidWasteException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.Locale;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;

// All calculations are performed by WasteController, not by the UI.
public class WasteDashboard extends JPanel {
    private static final Color PAPER = new Color(246,247,241);
    private static final Color INK = new Color(26,38,32);
    private static final Color MUTED = new Color(91,105,97);
    private static final Color LINE = new Color(219,225,216);
    private static final Color FOREST = new Color(21,43,36);
    private static final Color GREEN = new Color(184,229,143);
    private static final Color CREAM = new Color(236,242,226);
    private static final Color SOFT = new Color(158,181,168);
    private static final Color ERROR = new Color(170,49,34);
    private static final String FONT = chooseFont();
    private final JTextField id = field("101"), weight = field("100");
    private final JComboBox<String> category = new JComboBox<>(new String[]{"BIODEGRADABLE","RECYCLABLE","ELECTRONIC"});
    private final JLabel validation = label("Enter a batch and process it.", 13, MUTED, false);
    private final JLabel rate = label("", 13, MUTED, false);
    private final ResultPanel result = new ResultPanel();
    private WasteResult last;
    private static String chooseFont() {
        try {
            GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
            for (String file : new String[]{"IBMPlexSans_400Regular.ttf","IBMPlexSans_700Bold.ttf"}) {
                try (java.io.InputStream in = WasteDashboard.class.getResourceAsStream("/fonts/"+file)) {
                    if (in != null) env.registerFont(Font.createFont(Font.TRUETYPE_FONT,in));
                }
            }
        } catch (Exception ignored) { /* use the system fallback */ }
        for (String f : GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames())
            if (f.equalsIgnoreCase("IBM Plex Sans")) return f;
        return "SansSerif";
    }
    private static Font font(int n, boolean bold) { return new Font(FONT,bold?Font.BOLD:Font.PLAIN,n); }
    private static JLabel label(String s,int n,Color c,boolean bold) {
        JLabel l = new JLabel(s); l.setFont(font(n,bold)); l.setForeground(c); return l;
    }
    private static JTextField field(String value) {
        JTextField f=new JTextField(value); f.setFont(font(20,false)); f.setForeground(INK);
        f.setBackground(Color.WHITE); f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(LINE),new EmptyBorder(10,13,10,13)));
        return f;
    }
    private static JButton button(String s,Color bg,Color fg) {
        JButton b = new JButton(s); b.setFont(font(14,true)); b.setBackground(bg); b.setForeground(fg);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(bg),new EmptyBorder(13,16,13,16)));
        b.setFocusPainted(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }
    private static JPanel panel(LayoutManager layout,Color color) {
        JPanel p=new JPanel(layout); p.setBackground(color); return p;
    }
    private static void addAt(JPanel p,Component c,int row,int col,int span,double wx,double wy,int fill,Insets margin) {
        GridBagConstraints g=new GridBagConstraints(); g.gridx=col;g.gridy=row;g.gridwidth=span;
        g.weightx=wx;g.weighty=wy;g.fill=fill;g.anchor=GridBagConstraints.NORTHWEST;g.insets=margin;p.add(c,g);
    }
    public WasteDashboard() {
        super(new BorderLayout(0,22)); setBackground(PAPER); setBorder(new EmptyBorder(25,30,20,30));
        JPanel header=panel(new BorderLayout(),PAPER);
        JPanel mark=panel(new FlowLayout(FlowLayout.LEFT,10,0),PAPER);
        mark.add(new BrandMark()); mark.add(label("WASTE / CONTROL",15,INK,true));
        header.add(mark,BorderLayout.WEST);
        header.add(label("MUNICIPAL TREATMENT    /    JAVA MINI PROJECT",12,MUTED,true),BorderLayout.EAST);
        add(header,BorderLayout.NORTH);

        JPanel main=panel(new GridBagLayout(),PAPER);
        JPanel input=panel(new GridBagLayout(),PAPER);
        JPanel intro=panel(new GridLayout(3,1,0,5),PAPER);
        intro.add(label("BATCH INTAKE",12,MUTED,true));
        intro.add(label("Waste segregation",30,INK,true));
        intro.add(label("Select a treatment route and calculate material recovery.",13,MUTED,false));
        Insets z=new Insets(0,0,0,0);
        addAt(input,intro,0,0,2,1,0,GridBagConstraints.HORIZONTAL,new Insets(0,0,24,0));
        addAt(input,label("Batch ID",13,INK,true),1,0,1,1,0,GridBagConstraints.HORIZONTAL,new Insets(0,0,8,12));
        addAt(input,label("Total weight (kg)",13,INK,true),1,1,1,1,0,GridBagConstraints.HORIZONTAL,new Insets(0,0,8,0));
        addAt(input,id,2,0,1,1,0,GridBagConstraints.HORIZONTAL,new Insets(0,0,23,12));
        addAt(input,weight,2,1,1,1,0,GridBagConstraints.HORIZONTAL,new Insets(0,0,23,0));
        addAt(input,label("Waste category",13,INK,true),3,0,2,1,0,GridBagConstraints.HORIZONTAL,new Insets(0,0,8,0));
        category.setFont(font(17,true)); category.setForeground(INK);category.setBackground(Color.WHITE);
        category.setPreferredSize(new Dimension(250,49)); category.setSelectedItem("RECYCLABLE");
        addAt(input,category,4,0,2,1,0,GridBagConstraints.HORIZONTAL,z);
        updateRate();
        addAt(input,rate,5,0,2,1,0,GridBagConstraints.HORIZONTAL,new Insets(7,0,22,0));
        JButton clear=button("Reset",new Color(231,235,226),INK), process=button("Process batch",FOREST,Color.WHITE);
        JPanel actions=panel(new BorderLayout(10,0),PAPER);actions.add(clear,BorderLayout.WEST);actions.add(process,BorderLayout.CENTER);
        addAt(input,actions,6,0,2,1,0,GridBagConstraints.HORIZONTAL,z);
        addAt(input,validation,7,0,2,1,0,GridBagConstraints.HORIZONTAL,new Insets(12,0,20,0));
        JPanel rules=panel(new GridLayout(4,1,0,8),PAPER);
        rules.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,LINE),new EmptyBorder(13,0,0,0)));
        rules.add(label("TREATMENT ROUTES",11,MUTED,true));
        rules.add(route("BIODEGRADABLE","Composting","60%"));
        rules.add(route("RECYCLABLE","Recycling","80%"));
        rules.add(route("ELECTRONIC","Material recovery","40%"));
        addAt(input,rules,8,0,2,1,0,GridBagConstraints.HORIZONTAL,z);
        addAt(input,Box.createVerticalGlue(),9,0,2,1,1,GridBagConstraints.BOTH,z);

        addAt(main,input,0,0,1,0.46,1,GridBagConstraints.BOTH,new Insets(2,0,0,22));
        addAt(main,result,0,1,1,0.54,1,GridBagConstraints.BOTH,z);
        add(main,BorderLayout.CENTER);

        JPanel footer=panel(new BorderLayout(),PAPER);
        footer.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,0,0,0,LINE),new EmptyBorder(13,0,0,0)));
        footer.add(label("S.K. VIKAT  /  1DB25CS139     +     PAVITHRA S  /  1DB25CS118",12,MUTED,true),BorderLayout.WEST);
        JButton details=button("Java execution details",new Color(231,235,226),INK);
        details.setFont(font(12,true));details.setBorder(new EmptyBorder(8,12,8,12));
        footer.add(details,BorderLayout.EAST);add(footer,BorderLayout.SOUTH);

        category.addActionListener(e->updateRate());
        process.addActionListener(e->evaluate());
        weight.addActionListener(e->evaluate());id.addActionListener(e->evaluate());
        clear.addActionListener(e->{id.setText("");weight.setText("");category.setSelectedItem("BIODEGRADABLE");
            last=null;validation.setText("Enter a batch and process it.");validation.setForeground(MUTED);result.set(null,null);id.requestFocusInWindow();});
        details.addActionListener(e->showDetails());
    }
    private JPanel route(String title,String method,String percent) {
        JPanel p=panel(new BorderLayout(15,0),PAPER);
        p.add(label(title,10,INK,true),BorderLayout.WEST);
        p.add(label(method,12,MUTED,false),BorderLayout.CENTER);
        p.add(label(percent,13,INK,true),BorderLayout.EAST);return p;
    }
    private void updateRate() {
        switch (String.valueOf(category.getSelectedItem())) {
            case "BIODEGRADABLE": rate.setText("Composting  /  60% assumed recovery");break;
            case "ELECTRONIC":rate.setText("Material recovery  /  40% assumed recovery");break;
            default:rate.setText("Recycling  /  80% assumed recovery");
        }
    }
    private void evaluate() {
        try {
            int n;double w;
            try {n=Integer.parseInt(id.getText().trim());w=Double.parseDouble(weight.getText().trim());}
            catch(NumberFormatException e){throw new InvalidWasteException("Enter a valid batch ID and weight.");}
            last=WasteController.process(n,String.valueOf(category.getSelectedItem()),w);
            validation.setText("Batch "+n+" processed successfully.");validation.setForeground(new Color(30,112,69));
            result.set(last,null);
        } catch (InvalidWasteException e) {
            last=null;validation.setText(e.getMessage());validation.setForeground(ERROR);result.set(null,e.getMessage());
        }
    }
    private void showDetails() {
        String message = "WasteProcessor processor;\n"
            + "The selected class implements processWaste() and getRecoverableWeight().\n"
            + "WasteController validates inputs and invokes these interface methods.\n\n";
        if(last!=null) message += "Runtime implementation: "+last.processorClass+"\n\n"+last.format();
        else message += "Process a valid batch to see the runtime class and output.";
        JTextArea a=new JTextArea(message,9,48); a.setEditable(false); a.setFont(new Font("Monospaced",Font.PLAIN,13));
        a.setLineWrap(true);a.setWrapStyleWord(true);a.setBackground(PAPER);
        JOptionPane.showMessageDialog(this,new JScrollPane(a),"Java execution details",JOptionPane.INFORMATION_MESSAGE);
    }
    public static void showWindow() {
        UIManager.put("ComboBox.font",font(17,true));
        JFrame frame=new JFrame("Smart Waste Segregation System");frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new WasteDashboard());frame.setMinimumSize(new Dimension(1000,720));frame.setSize(1160,780);
        frame.setLocationRelativeTo(null);frame.setVisible(true);
    }

    private static class BrandMark extends JComponent {
        BrandMark(){setPreferredSize(new Dimension(27,27));}
        protected void paintComponent(Graphics g) {
            Graphics2D a=(Graphics2D)g.create();a.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            a.setColor(FOREST);a.fillRoundRect(0,0,27,27,7,7);a.setColor(GREEN);
            a.fillRect(6,6,6,15);a.fillRect(14,6,7,6);a.fillRect(14,14,7,7);a.dispose();
        }
    }
    private static class ResultPanel extends JPanel {
        WasteResult r;String error;
        ResultPanel(){setOpaque(false);setPreferredSize(new Dimension(503,565));}
        void set(WasteResult r,String error){this.r=r;this.error=error;repaint();}
        private void str(Graphics2D g,String s,int x,int y,int n,Color c,boolean b) {
            g.setColor(c);g.setFont(font(n,b));g.drawString(s,x,y);
        }
        private void line(Graphics2D g,int x,int y,int x2,int y2){g.setColor(new Color(61,83,72));g.drawLine(x,y,x2,y2);}
        private String kg(double n){return String.format(Locale.ROOT,"%.2f kg",n);}
        @Override protected void paintComponent(Graphics raw) {
            Graphics2D g=(Graphics2D)raw.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(), h=getHeight(), x=29, right=w-29, content=w-58;
            g.setColor(FOREST);g.fillRoundRect(0,0,w,h,18,18);
            str(g,"RECOVERY ASSESSMENT",x,38,12,SOFT,true);
            line(g,x,56,right,56);
            if(error!=null){
                str(g,"BATCH REJECTED",x,100,13,new Color(247,174,155),true);
                str(g,"Invalid input",x,146,33,Color.WHITE,true);
                str(g,"InvalidWasteException",x,191,17,new Color(247,174,155),true);
                str(g,error,x,222,15,Color.WHITE,false);
                str(g,"Correct the batch details and try again.",x,270,13,SOFT,false);
            }else if(r==null){
                str(g,"AWAITING BATCH",x,104,12,GREEN,true);
                str(g,"Material recovery",x,155,30,Color.WHITE,true);
                str(g,"Results will appear after processing.",x,190,15,SOFT,false);
                g.setColor(new Color(48,73,61));g.fillRoundRect(x,245,content,18,7,7);
                str(g,"Recoverable weight",x,301,14,SOFT,false);
                str(g,"Residual weight",x,365,14,SOFT,false);
            }else{
                int recovery=(int)Math.round(100*r.recoverable/r.total);
                str(g,"BATCH "+r.batchId+"  /  PROCESSED",x,96,12,GREEN,true);
                str(g,r.method,x,140,34,Color.WHITE,true);
                str(g,r.category+"  /  "+kg(r.total)+" input",x,170,13,SOFT,false);
                line(g,x,192,right,192);
                str(g,"Recoverable weight",x,223,14,CREAM,false);
                str(g,kg(r.recoverable),x,273,41,GREEN,true);
                str(g,recovery+"% recovered",x,295,13,SOFT,false);
                int bw=content, rw=(int)Math.round(bw*r.recoverable/r.total);
                g.setColor(new Color(81,103,89));g.fillRoundRect(x,321,bw,20,9,9);
                g.setColor(GREEN);g.fillRoundRect(x,321,rw,20,9,9);
                str(g,recovery+"% recovery",x,365,12,CREAM,true);
                String residual=(100-recovery)+"% residual";
                g.setFont(font(12,true));str(g,residual,right-g.getFontMetrics().stringWidth(residual),365,12,CREAM,true);
                line(g,x,387,right,387);
                str(g,"Residual weight",x,418,14,CREAM,false);
                str(g,kg(r.residual),x,458,30,Color.WHITE,true);
                str(g,"Mass balance: "+kg(r.total)+" input = recovery + residual",x,485,12,SOFT,false);
            }
            int fy=h-49; if(fy>505){
                line(g,x,fy-16,right,fy-16);
                str(g,"RECOVERY RATES ARE EXERCISE ASSUMPTIONS",x,fy+4,11,SOFT,true);
            }
            g.dispose();
        }
    }

    // Render the real Swing panel, without a display server, for reproducible report screenshots.
    public static void main(String[] args) throws Exception {
        if(args.length != 4) throw new IllegalArgumentException("Usage: preview.png batch category weight");
        SwingUtilities.invokeAndWait(()->{
            try {
                WasteDashboard panel=new WasteDashboard();
                panel.id.setText(args[1]);panel.category.setSelectedItem(args[2]);panel.weight.setText(args[3]);panel.evaluate();
                panel.setSize(1160,780);layoutAll(panel);
                BufferedImage image=new BufferedImage(1160,780,BufferedImage.TYPE_INT_RGB);
                Graphics2D g=image.createGraphics();panel.printAll(g);g.dispose();
                ImageIO.write(image,"png",new File(args[0]));
            }catch(Exception e){throw new RuntimeException(e);}
        });
    }
    private static void layoutAll(Container c){c.doLayout();for(Component child:c.getComponents())if(child instanceof Container)layoutAll((Container)child);}
}
