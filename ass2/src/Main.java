import java.awt.BorderLayout;
import java.awt.Font;
import java.io.FileReader;
import java.io.Reader;
import javax.swing.*;

import simulator.Machine;

public class Main {

    public static void main(String[] args) throws Exception {
        if (args.length!=1) {System.err.println("Uporaba: java Main program.obj"); return;}

        Machine m=new Machine();
        try (Reader r=new FileReader(args[0])) {
            if (!m.loadSection(r)) {System.err.println("Nalaganje ni uspelo"); return;}
        }
        SwingUtilities.invokeLater(() -> okno(m));
    }

    private static void okno(Machine m) {
        JTextArea registri=new JTextArea(30, 60);
        registri.setEditable(false);
        registri.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));

        JButton step=new JButton("Step");
        JButton start=new JButton("Start");
        JButton stop=new JButton("Stop");
        step.addActionListener(e -> {if (!m.isRunning()) m.step();});
        start.addActionListener(e -> m.start());
        stop.addActionListener(e -> m.stop());

        JPanel gumbi=new JPanel();
        gumbi.add(step);
        gumbi.add(start);
        gumbi.add(stop);

        //osvezuj prikaz 10-krat na sekundo
        new Timer(100, e -> registri.setText(String.format(
            " A  %06X%n X  %06X%n L  %06X%n B  %06X%n S  %06X%n T  %06X%n PC %06X%n SW %06X%n %s%n"+
            "Hitrost: %d[kHz]",
            m.getA(), m.getX(), m.getL(), m.getB(), m.getS(), m.getT(), m.getPC(), m.getSW(),
            m.isRunning() ? "teče" : "ustavljen", m.getSpeed()))).start();

        JFrame f=new JFrame("SIC/XE "+m.getProgName());
        f.add(registri, BorderLayout.CENTER);
        f.add(gumbi, BorderLayout.SOUTH);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.pack();
        f.setVisible(true);
    }
}
