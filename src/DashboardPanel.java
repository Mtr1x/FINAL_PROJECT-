import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class DashboardPanel extends JPanel {
    private final ScreenRouter router;
    private JLabel welcome;

    static final Color BG     = new Color(0x0D0C1D), SIDEBAR = new Color(0x100F1F),
                       CARD   = new Color(0x181630), PURPLE  = new Color(0x7B61FF),
                       CYAN   = new Color(0x00D4C8), PINK    = new Color(0xFF3D9A),
                       TEXT   = new Color(0xF0EDFF), MUTED   = new Color(0x8A85AA);

    public DashboardPanel(ScreenRouter router) {
        this.router = router;
        setLayout(new BorderLayout());
        setBackground(BG);

        add(buildSidebar(), BorderLayout.WEST);
        JScrollPane scroll = new JScrollPane(buildContent());
        scroll.setBorder(null); scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    public void setUserDisplay(String display) {
        if (welcome == null) return;
        welcome.setText(display == null || display.trim().isEmpty() ? "User" : display.trim());
    }

    // ── SIDEBAR ─────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sb = new JPanel(new BorderLayout());
        sb.setBackground(SIDEBAR); sb.setPreferredSize(new Dimension(200, 0));

        JPanel top = new JPanel(); top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false); top.setBorder(new EmptyBorder(26, 18, 10, 14));

        JLabel title = new JLabel("SecureVault");
        title.setForeground(TEXT); title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setAlignmentX(LEFT_ALIGNMENT); top.add(title);
        top.add(Box.createVerticalStrut(28));

        addSection(top, "PROFILE");
        addItem(top, "My Account", false); addItem(top, "Settings", false);
        top.add(Box.createVerticalStrut(14));
        addSection(top, "SECURITY");
        addItem(top, "Passwords", false); addItem(top, "Vault", false);
        addItem(top, "Activity Log", true);
        top.add(Box.createVerticalStrut(14));
        addSection(top, "ANALYTICS");
        addItem(top, "Overview", false); addItem(top, "Reports", false);
        addItem(top, "Statistics", false);
        top.add(Box.createVerticalStrut(14));
        addSection(top, "SYSTEM");
        addItem(top, "Backup", false); addItem(top, "Logs", false);
        sb.add(top, BorderLayout.NORTH);

        JPanel bot = new JPanel(new GridBagLayout());
        bot.setOpaque(false); bot.setBorder(new EmptyBorder(12, 16, 22, 16));
        GridBagConstraints bc = new GridBagConstraints();
        bc.gridx = 0; bc.weightx = 1; bc.fill = GridBagConstraints.HORIZONTAL;
        welcome = new JLabel("User");
        welcome.setForeground(MUTED); welcome.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        bc.gridy = 0; bc.insets = new Insets(0, 0, 10, 0); bot.add(welcome, bc);
        StyledButton lo = new StyledButton("Logout", 8);
        lo.setBackground(new Color(0x3D1F5C)); lo.setForeground(Color.WHITE);
        lo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lo.setPreferredSize(new Dimension(160, 38));
        lo.addActionListener(e -> router.showLogin());
        bc.gridy = 1; bc.insets = new Insets(0, 0, 0, 0); bot.add(lo, bc);
        sb.add(bot, BorderLayout.SOUTH);
        return sb;
    }
    private void addSection(JPanel p, String t) {
        JLabel l = new JLabel(t); l.setForeground(PURPLE);
        l.setFont(new Font("Segoe UI", Font.BOLD, 10)); l.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(5));
    }
    private void addItem(JPanel p, String t, boolean active) {
        JLabel l = new JLabel("  " + t);
        l.setForeground(active ? TEXT : MUTED);
        l.setFont(new Font("Segoe UI", active ? Font.BOLD : Font.PLAIN, 13));
        l.setAlignmentX(LEFT_ALIGNMENT);
        if (active) { l.setOpaque(true); l.setBackground(new Color(0x2A2050)); l.setBorder(new EmptyBorder(3,6,3,6)); }
        p.add(l); p.add(Box.createVerticalStrut(3));
    }

    // ── CONTENT ─────────────────────────────────────────────────────────────
    private JPanel buildContent() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false); p.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints c = new GridBagConstraints(); c.fill = GridBagConstraints.BOTH; c.weighty = 0;

        c.gridy = 0;
        c.gridx=0; c.weightx=0.28; c.insets=new Insets(0,0,14,12);
        p.add(gradCard("Avg First Reply Time","30","h","15","min",new Color(0x8B5CF6),new Color(0xEC4899)),c);
        c.gridx=1; c.weightx=0.28;
        p.add(gradCard("Avg Full Resolve Time","22","h","40","min",new Color(0x06B6D4),new Color(0x7C3AED)),c);
        c.gridx=2; c.weightx=0.22;
        p.add(metricCard("Messages","+20%",PINK),c);
        c.gridx=3; c.weightx=0.22; c.insets=new Insets(0,0,14,0);
        p.add(metricCard("Emails","+33%",CYAN),c);

        c.gridy=1; c.weighty=0.45;
        c.gridx=0; c.gridwidth=3; c.weightx=0.75; c.insets=new Insets(0,0,14,12);
        p.add(wrap("Tickets Created vs Tickets Solved", new LineChart()),c);
        c.gridx=3; c.gridwidth=1; c.weightx=0.25; c.insets=new Insets(0,0,14,0);
        p.add(wrap("First Reply & Resolve Time", new AreaChart()),c);

        c.gridy=2; c.weighty=0.45;
        c.gridx=0; c.gridwidth=1; c.weightx=0.26; c.insets=new Insets(0,0,0,12);
        p.add(wrap("Tickets By Type", new DonutChart(new int[]{44,25,19,12},
            new Color[]{CYAN,PURPLE,PINK,new Color(0x10B981)}, new String[]{"Sales","Setup","Bug","Features"})),c);
        c.gridx=1; c.weightx=0.26;
        p.add(wrap("New vs Returned Tickets", new DonutChart(new int[]{37,63},
            new Color[]{PURPLE,PINK}, new String[]{"New Tickets","Returned"})),c);
        c.gridx=2; c.gridwidth=2; c.weightx=0.48; c.insets=new Insets(0,0,0,0);
        p.add(wrap("Tickets / Week Day", new BarChart()),c);
        return p;
    }

    private JPanel gradCard(String title,String n1,String u1,String n2,String u2,Color c1,Color c2) {
        return new JPanel() {
            { setPreferredSize(new Dimension(10,110)); setOpaque(false); }
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int w=getWidth(),h=getHeight();
                g2.setPaint(new GradientPaint(0,0,c1,w,h,c2)); g2.fillRoundRect(0,0,w,h,16,16);
                g2.setColor(new Color(255,255,255,170)); g2.setFont(new Font("Segoe UI",Font.PLAIN,12));
                g2.drawString(title,18,26);
                g2.setColor(Color.WHITE); g2.setFont(new Font("Segoe UI",Font.BOLD,44));
                FontMetrics fm=g2.getFontMetrics(); int y=h-16,x=18;
                g2.drawString(n1,x,y); x+=fm.stringWidth(n1)+3;
                g2.setFont(new Font("Segoe UI",Font.PLAIN,13)); g2.setColor(new Color(220,215,255));
                g2.drawString(u1,x,y-10); x+=g2.getFontMetrics().stringWidth(u1)+12;
                g2.setFont(new Font("Segoe UI",Font.BOLD,44)); g2.setColor(Color.WHITE);
                g2.drawString(n2,x,y); x+=fm.stringWidth(n2)+3;
                g2.setFont(new Font("Segoe UI",Font.PLAIN,13)); g2.setColor(new Color(220,215,255));
                g2.drawString(u2,x,y-10); g2.dispose();
            }
        };
    }
    private JPanel metricCard(String name,String badge,Color col) {
        RoundedPanel p=new RoundedPanel(14); p.setBackground(CARD);
        p.setLayout(new BorderLayout()); p.setBorder(new EmptyBorder(16,18,16,18));
        p.setPreferredSize(new Dimension(10,110));
        JLabel nm=new JLabel(name); nm.setForeground(MUTED); nm.setFont(new Font("Segoe UI",Font.BOLD,13));
        JLabel bg=new JLabel(badge); bg.setForeground(col); bg.setFont(new Font("Segoe UI",Font.BOLD,28));
        p.add(nm,BorderLayout.NORTH); p.add(bg,BorderLayout.CENTER); return p;
    }
    private JPanel wrap(String title,JPanel chart) {
        RoundedPanel p=new RoundedPanel(14); p.setBackground(CARD);
        p.setLayout(new BorderLayout(0,8)); p.setBorder(new EmptyBorder(14,14,12,14));
        JLabel t=new JLabel(title); t.setForeground(TEXT); t.setFont(new Font("Segoe UI",Font.BOLD,13));
        p.add(t,BorderLayout.NORTH); p.add(chart,BorderLayout.CENTER); return p;
    }

    // ── CHARTS ──────────────────────────────────────────────────────────────
    static class LineChart extends JPanel {
        private static final int[] sol={30,45,35,50,68,55,60,48,52,65,58,70};
        private static final int[] cre={20,35,28,42,55,40,50,38,45,55,48,60};
        private static final String[] mo={"Jan","Feb","Mar","Apr","May","Jun","Jul"};
        LineChart(){setOpaque(false);setPreferredSize(new Dimension(0,160));}
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g); Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight(),px=28,py=8,pw=w-px-8,ph=h-py-28;
            if(pw<10||ph<10){g2.dispose();return;}
            g2.setColor(new Color(0x2A2650));
            for(int i=0;i<=4;i++){int y=py+ph-i*ph/4; g2.drawLine(px,y,px+pw,y);}
            drawL(g2,sol,PURPLE,px,py,pw,ph,true); drawL(g2,cre,CYAN,px,py,pw,ph,false);
            g2.setColor(MUTED); g2.setFont(new Font("Segoe UI",Font.PLAIN,10));
            for(int i=0;i<mo.length;i++){int x=px+i*pw/(mo.length-1); g2.drawString(mo[i],x-8,py+ph+18);}
            g2.dispose();
        }
        private void drawL(Graphics2D g2,int[] d,Color col,int px,int py,int pw,int ph,boolean fill){
            int n=d.length,max=80; int[]xs=new int[n],ys=new int[n];
            for(int i=0;i<n;i++){xs[i]=px+i*pw/(n-1);ys[i]=py+ph-d[i]*ph/max;}
            if(fill){
                int[]fx=java.util.Arrays.copyOf(xs,n+2),fy=java.util.Arrays.copyOf(ys,n+2);
                fx[n]=xs[n-1];fy[n]=py+ph;fx[n+1]=xs[0];fy[n+1]=py+ph;
                g2.setPaint(new GradientPaint(0,py,new Color(col.getRed(),col.getGreen(),col.getBlue(),50),0,py+ph,new Color(0,0,0,0)));
                g2.fillPolygon(fx,fy,n+2);
            }
            g2.setColor(col); g2.setStroke(new BasicStroke(2.5f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            for(int i=0;i<n-1;i++) g2.drawLine(xs[i],ys[i],xs[i+1],ys[i+1]);
            int hi=4; g2.setColor(Color.WHITE); g2.setStroke(new BasicStroke(1));
            g2.fillOval(xs[hi]-5,ys[hi]-5,10,10); g2.setColor(col); g2.drawOval(xs[hi]-5,ys[hi]-5,10,10);
        }
    }
    static class AreaChart extends JPanel {
        AreaChart(){setOpaque(false);}
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g); Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight();
            drawA(g2,new int[]{20,35,25,50,40,60,45,55,30,50},PURPLE,w,h);
            drawA(g2,new int[]{10,20,15,30,25,45,30,40,20,35},CYAN,w,h); g2.dispose();
        }
        private void drawA(Graphics2D g2,int[]d,Color col,int w,int h){
            int n=d.length,max=70,px=8,py=14,pw=w-16,ph=h-28;
            if(pw<=0||ph<=0) return;
            int[]xs=new int[n],ys=new int[n];
            for(int i=0;i<n;i++){xs[i]=px+i*pw/(n-1);ys[i]=py+ph-d[i]*ph/max;}
            int[]fx=java.util.Arrays.copyOf(xs,n+2),fy=java.util.Arrays.copyOf(ys,n+2);
            fx[n]=xs[n-1];fy[n]=py+ph;fx[n+1]=xs[0];fy[n+1]=py+ph;
            g2.setPaint(new GradientPaint(0,py,new Color(col.getRed(),col.getGreen(),col.getBlue(),80),0,py+ph,new Color(0,0,0,0)));
            g2.fillPolygon(fx,fy,n+2);
            g2.setColor(col); g2.setStroke(new BasicStroke(2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
            for(int i=0;i<n-1;i++) g2.drawLine(xs[i],ys[i],xs[i+1],ys[i+1]);
        }
    }
    static class DonutChart extends JPanel {
        private final int[]vals; private final Color[]cols; private final String[]labs;
        DonutChart(int[]v,Color[]c,String[]l){vals=v;cols=c;labs=l;setOpaque(false);}
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g); Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight(),size=Math.min(w*55/100,h-16);
            if(size<20){g2.dispose();return;}
            int cx=size/2+6,cy=h/2,total=0; for(int v:vals) total+=v;
            float start=-90; g2.setStroke(new BasicStroke(20,BasicStroke.CAP_BUTT,BasicStroke.JOIN_MITER));
            for(int i=0;i<vals.length;i++){
                float sw=360f*vals[i]/total; g2.setColor(cols[i]);
                g2.drawArc(cx-size/2,cy-size/2,size,size,(int)start,(int)sw-2); start+=sw;
            }
            g2.setFont(new Font("Segoe UI",Font.PLAIN,11));
            int lx=cx+size/2+10,ly=cy-labs.length*16/2;
            for(int i=0;i<labs.length;i++){
                g2.setColor(cols[i]); g2.fillOval(lx,ly+i*18+2,8,8);
                g2.setColor(MUTED); g2.drawString(labs[i],lx+13,ly+i*18+11);
            }
            g2.dispose();
        }
    }
    static class BarChart extends JPanel {
        private static final int[]a={45,20,55,70,90,65,50},b={30,15,40,55,75,50,35};
        private static final String[]days={"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};
        BarChart(){setOpaque(false);setPreferredSize(new Dimension(0,160));}
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g); Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight(),n=days.length,max=100,px=10,py=10,pw=w-20,ph=h-30;
            if(pw<=0||ph<=0){g2.dispose();return;}
            int bw=pw/(n*3),gap=bw;
            for(int i=0;i<n;i++){
                int x=px+gap/2+i*(bw*2+gap+4),bh1=a[i]*ph/max,bh2=b[i]*ph/max;
                g2.setPaint(new GradientPaint(x,py+ph-bh1,CYAN,x,py+ph,PURPLE));
                g2.fillRoundRect(x,py+ph-bh1,bw,bh1,4,4);
                g2.setPaint(new GradientPaint(x+bw+2,py+ph-bh2,new Color(0xA78BFF),x+bw+2,py+ph,new Color(0x5B3CCC)));
                g2.fillRoundRect(x+bw+2,py+ph-bh2,bw,bh2,4,4);
                g2.setColor(MUTED); g2.setFont(new Font("Segoe UI",Font.PLAIN,9));
                g2.drawString(days[i],x-1,py+ph+18);
            }
            g2.dispose();
        }
    }

}
