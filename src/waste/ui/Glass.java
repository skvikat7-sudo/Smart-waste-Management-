package waste.ui;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.Random;

/** Offscreen scenery and a cached, rounded lens. No desktop capture or network calls. */
final class Glass {
    static Graphics2D smooth(Graphics raw) {
        Graphics2D g = (Graphics2D) raw.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }

    // Draw each ridge at a different scale, with reflected silhouettes in the lake.
    static BufferedImage landscape(int w, int h) {
        BufferedImage img = new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(w/1080., h/680.);
        g.setPaint(new LinearGradientPaint(0,0,0,680,
            new float[]{0,.28f,.52f,.55f,.78f,1},
            new Color[]{new Color(0x2356a3),new Color(0x72bbec),new Color(0xffeac3),
                new Color(0x92ddea),new Color(0x18749e),new Color(0x062849)}));
        g.fillRect(0,0,1080,680);
        g.setPaint(new RadialGradientPaint(615,284,285,new float[]{0,1},
                new Color[]{new Color(255,245,205,220),new Color(255,229,205,0)}));
        g.fillRect(0,0,1080,420);
        g.setColor(new Color(255,255,243,242));
        g.fillOval(586,239,58,58);
        Random rnd = new Random(19);
        for(int i=0;i<50;i++){
            g.setColor(new Color(255,250,230,rnd.nextInt(26)));
            g.fillOval(rnd.nextInt(1300)-200,95+rnd.nextInt(185),rnd.nextInt(280)+18,rnd.nextInt(5)+1);
        }
        int[] colors={0x88aace,0x508bb6,0x286a95,0x125674,0x073f57,0x042e44};
        for(int k=0;k<colors.length;k++){
            int shore=362+8*k;
            Path2D ridge=new Path2D.Double();
            ridge.moveTo(0,shore);
            double noise=0;
            for(int x=0;x<=1080;x++){
                double slope=Math.abs(x-595.)/550;
                double height=(250-22*k)*slope+Math.sin(x*.015+2*k)*27+
                        Math.cos(x*.029+k)*12+Math.sin(x*.073)*4+42-20*k;
                noise=noise*.94+(rnd.nextDouble()-.5)*4;
                double y=shore-Math.max(0,height+noise);
                ridge.lineTo(x,y);
                if(k>=3 && y<shore && x%4==0){
                    double tree=(3+rnd.nextDouble()*6)*(k-2);
                    ridge.lineTo(x-3,y+1);
                    ridge.lineTo(x,y-tree);
                    ridge.lineTo(x+3,y+1);
                }
            }
            ridge.lineTo(1080,shore);
            ridge.closePath();
            g.setPaint(new GradientPaint(0,shore-180,new Color(colors[k]),0,shore,new Color(colors[k]).brighter()));
            g.fill(ridge);
            g.setColor(new Color(colors[k]));
            g.fill(new AffineTransform(1,0,0,-.73,0,1.73*shore).createTransformedShape(ridge));
        }
        g.setPaint(new GradientPaint(0,370,new Color(0,50,80,0),0,680,new Color(1,25,52,208)));
        g.fillRect(0,370,1080,310);
        for(int i=0;i<1300;i++){
            int x=rnd.nextInt(1080), y=370+rnd.nextInt(310);
            g.setColor(new Color(213,252,255,rnd.nextInt(36)));
            g.drawLine(x,y,x+rnd.nextInt(68),y);
        }
        g.dispose();
        return img;
    }

    // Downsample to diffuse the background. The bevel samples along the inward
    // normal of the rounded boundary, smoothly returning to zero shift inside.
    static BufferedImage lens(BufferedImage scene,int x,int y,int w,int h,int r,int blur) {
        BufferedImage small=new BufferedImage(Math.max(1,scene.getWidth()/blur),
                Math.max(1,scene.getHeight()/blur),BufferedImage.TYPE_INT_RGB);
        Graphics2D g=small.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(scene,0,0,small.getWidth(),small.getHeight(),null);
        g.dispose();
        BufferedImage soft=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        g=soft.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(small,-x,-y,scene.getWidth(),scene.getHeight(),null);
        g.dispose();
        BufferedImage out=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
        for(int j=0;j<h;j++) for(int i=0;i<w;i++){
            double dx=i-Math.max(r,Math.min(w-r,i)),dy=j-Math.max(r,Math.min(h-r,j));
            double length=Math.sqrt(dx*dx+dy*dy);
            double d=r-length;
            double t=Math.max(0,1-d/Math.min(19,r));
            double bend=length==0||d<0?0:Math.min(32,r*.78)*t*t/length;
            int u=(int)Math.round(i-dx*bend),v=(int)Math.round(j-dy*bend);
            out.setRGB(i,j,soft.getRGB(u,v));
        }
        BufferedImage mask=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        g=mask.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new TexturePaint(out,new Rectangle(w,h)));
        g.fillRoundRect(0,0,w,h,2*r,2*r);
        g.dispose();
        return mask;
    }

    static void rim(Graphics2D g,int w,int h,int radius,float light){
        int arc=2*radius;
        g.setPaint(new LinearGradientPaint(0,0,0,h,new float[]{0,.08f,.45f,.95f,1},
            new Color[]{new Color(255,255,255,90),new Color(255,255,255,25),new Color(255,255,255,0),
                        new Color(200,238,255,16),new Color(244,255,255,96)}));
        g.fillRoundRect(0,0,w,h,arc,arc);
        g.setPaint(new LinearGradientPaint(0,0,w,h,new float[]{0,.18f,.44f,.7f,1},
                new Color[]{Color.WHITE,new Color(255,255,255,130),new Color(255,255,255,48),
                        new Color(255,255,255,125),Color.WHITE}));
        g.setStroke(new BasicStroke(1.6f));
        g.draw(new RoundRectangle2D.Float(1,1,w-2,h-2,arc,arc));
        g.setPaint(new RadialGradientPaint(w*light,0,Math.max(30,w*.38f),new float[]{0,1},
                new Color[]{Color.WHITE,new Color(255,255,255,0)}));
        g.setStroke(new BasicStroke(3));
        g.draw(new RoundRectangle2D.Float(2,2,w-4,h-4,arc-4,arc-4));
    }
}
