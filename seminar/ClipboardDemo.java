import javax.swing.*;

import java.awt.*;
import java.awt.datatransfer.*;


public class ClipboardDemo implements Transferable, ClipboardOwner {
    
    private final JTextArea log=new JTextArea(50,70);
    private Clipboard clipboard=Toolkit.getDefaultToolkit().getSystemClipboard();
    private int count=0;

    @Override
    public void lostOwnership(Clipboard clipboard,Transferable contents) {
        String data="Nekdo je prevzel kontrolo nad odložiščem\n";
        System.out.println(data);
        SwingUtilities.invokeLater(()->log.append(data));
    }

    //to je paste
    @Override   
    public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
        if (!isDataFlavorSupported(flavor)) throw new UnsupportedFlavorException(flavor);
        String data="Podatki so poslani\nZahteva #"+(++count)+"\n";
        System.out.println(data);
        SwingUtilities.invokeLater(()->log.append(data));
        return data;
    }

    @Override
    public DataFlavor[] getTransferDataFlavors() {
        return new DataFlavor[] {DataFlavor.stringFlavor};
    }

    @Override
    public boolean isDataFlavorSupported(DataFlavor flavor) {
        return DataFlavor.stringFlavor.equals(flavor);
    }


    public static void main(String args[]) {
        SwingUtilities.invokeLater(()->new ClipboardDemo().okno());
    }

    public void okno() {
        
        log.setEditable(false);
        log.setFont(new Font(Font.MONOSPACED,Font.PLAIN,16));

        JButton copy=new JButton("Copy");
        copy.addActionListener(a -> {
            clipboard.setContents(this,this);
            System.out.println("Kopirano, sedaj sem jaz lastnik odložišča\n");
            log.append("Kopirano, sedaj sem jaz lastnik odložišča\n");
        });
        JPanel gumbi=new JPanel();
        gumbi.add(copy);


        JFrame f=new JFrame("ClipboardDemo");
        f.add(new JScrollPane(log),BorderLayout.CENTER);
        f.add(gumbi, BorderLayout.SOUTH);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.pack();
        f.setVisible(true);
    }
}