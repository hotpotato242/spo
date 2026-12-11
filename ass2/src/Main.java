import java.awt.BorderLayout;
import java.awt.Font;
import java.io.FileReader;
import java.io.Reader;
import javax.swing.*;

import simulator.Machine;

public class Main {

    private static int zacetekPomnilnika=0;
    public static void main(String[] args) throws Exception {
        if (args.length!=1) {System.err.println("Uporaba: java Main program.obj"); return;}

        Machine m=new Machine();
        try (Reader r=new FileReader(args[0])) {
            if (!m.loadSection(r)) {System.err.println("Nalaganje ni uspelo"); return;}
        }
        SwingUtilities.invokeLater(() -> okno(m));
    }

    private static void okno(Machine m) {
        JTextArea registri=new JTextArea(40, 70);
        registri.setEditable(false);
        registri.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));

        

        JButton step=new JButton("Step");
        JButton start=new JButton("Start");
        JButton stop=new JButton("Stop");
        JButton premikPomnilnikGor=new JButton("^");
        JButton premikPomnilnikDol=new JButton("ˇ");
        step.addActionListener(e -> {if (!m.isRunning()) m.step();});
        start.addActionListener(e -> m.start());
        stop.addActionListener(e -> m.stop());
        
        JTextField naslov=new JTextField(String.format("%X", zacetekPomnilnika),8);
        naslov.addActionListener(e -> {
            try {
                int tmp=Integer.parseInt(naslov.getText().trim());
                if (tmp<0 || tmp>0xFFFFF-127) {}
                else {zacetekPomnilnika=Integer.parseInt(naslov.getText().trim());}
            } catch (NumberFormatException e1) {}
            naslov.setText(String.format("%X", zacetekPomnilnika));
        });

        premikPomnilnikGor.addActionListener(e -> {
            zacetekPomnilnika-=128;
            if (zacetekPomnilnika<0 || zacetekPomnilnika>0xFFFFF-127) zacetekPomnilnika=0;
        });

        premikPomnilnikDol.addActionListener(e -> {
            zacetekPomnilnika+=128;
            if (zacetekPomnilnika<0 || zacetekPomnilnika>0xFFFFF-127) zacetekPomnilnika=0;
        });

        JTextField hitrost=new JTextField(String.valueOf(m.getSpeed()), 6);
        hitrost.addActionListener(e -> {
            try {
                int tmp=Integer.parseInt(hitrost.getText().trim());
                if (tmp<0 || tmp>1000) {}//pusti staro hitrost
                else {m.setSpeed(Integer.parseInt(hitrost.getText().trim()));}
            } catch (NumberFormatException e1) {}
            hitrost.setText(String.valueOf(m.getSpeed()));
        });
        JButton undo=new JButton("Undo");
        undo.addActionListener(e -> {
            m.undo();
        });
        
        
        JPanel gumbi=new JPanel();
        gumbi.add(step);
        gumbi.add(start);
        gumbi.add(stop);
        gumbi.add(new JLabel("Hitrost [kHz]: "));
        gumbi.add(hitrost);
        gumbi.add(premikPomnilnikDol);
        gumbi.add(premikPomnilnikGor);
        gumbi.add(new JLabel("Naslov"));
        gumbi.add(naslov);
        gumbi.add(undo);

        //osvezuj prikaz 10-krat na sekundo
        new Timer(100, e -> registri.setText(String.format(
            " A  %06X%n X  %06X%n L  %06X%n B  %06X%n S  %06X%n T  %06X%n PC %06X%n SW %06X%n %s%n"
            +"Hitrost: %d kHz%n%n"+"%s",
            m.getA(), m.getX(), m.getL(), m.getB(), m.getS(), m.getT(), m.getPC(), m.getSW(),
            m.isRunning() ? "teče" : "ustavljen", m.getSpeed(), pomnilnik(m)))).start();

        JFrame f=new JFrame("SIC/XE "+m.getProgName());
        f.add(registri, BorderLayout.CENTER);
        f.add(gumbi, BorderLayout.SOUTH);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.pack();
        f.setVisible(true);
    }

    private static String pomnilnik(Machine m) {
        StringBuilder sb=new StringBuilder();
        for (int vrstica=0;vrstica<8;vrstica++) {
            int addr=zacetekPomnilnika+vrstica*16;
            sb.append(String.format(" %05X:", addr));
            for (int i=0; i<16; i++) {
                sb.append(String.format(" %02X", m.getByte(addr+i)));
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
