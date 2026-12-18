import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.io.File;
import java.nio.file.Files;
import java.util.List;

public class Main {
    static File file;
    static int deg;
    static JFrame f = new JFrame("PDF Rotate");
    static JPanel pages = new JPanel(new GridLayout(0, 10));
    static JScrollPane sp = new JScrollPane(pages);
    static JCheckBox override = new JCheckBox("Override original");
    static JButton save = new JButton("Save");
    static JLabel status = new JLabel();

    public static void main(String[] args) {
        sp.setPreferredSize(new Dimension(0, 100));
        sp.setVisible(false);
        save.setVisible(false);
        save.addActionListener(e -> rotate());
        JPanel top = new JPanel(new BorderLayout());
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.add(override);
        row.add(status);
        top.add(row, BorderLayout.NORTH);
        top.add(sp, BorderLayout.CENTER);
        top.add(save, BorderLayout.SOUTH);
        JPanel zones = new JPanel(new GridLayout(1, 2, 10, 10));
        zones.add(zone("Clockwise", 90));
        zones.add(zone("Anticlockwise", -90));
        f.add(top, BorderLayout.NORTH);
        f.add(zones);
        f.setSize(600, 400);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setVisible(true);
    }

    static JLabel zone(String text, int d) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setBorder(BorderFactory.createDashedBorder(null));
        l.setTransferHandler(new TransferHandler() {
            public boolean canImport(TransferSupport s) {
                return s.isDataFlavorSupported(DataFlavor.javaFileListFlavor);
            }
            @SuppressWarnings("unchecked")
            public boolean importData(TransferSupport s) {
                try {
                    file = ((List<File>) s.getTransferable().getTransferData(DataFlavor.javaFileListFlavor)).get(0);
                    deg = d;
                    int n;
                    try (PDDocument doc = Loader.loadPDF(file)) { n = doc.getNumberOfPages(); }
                    pages.removeAll();
                    for (int i = 1; i <= n; i++) pages.add(new JCheckBox("" + i, true));
                    sp.setVisible(n > 1);
                    save.setVisible(n > 1);
                    f.revalidate();
                    if (n == 1) rotate();
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(f, e);
                }
                return true;
            }
        });
        return l;
    }

    static void rotate() {
        try (PDDocument d = Loader.loadPDF(Files.readAllBytes(file.toPath()))) {
            for (int i = 0; i < pages.getComponentCount(); i++)
                if (((JCheckBox) pages.getComponent(i)).isSelected()) {
                    var p = d.getPage(i);
                    p.setRotation(p.getRotation() + deg);
                }
            File out = override.isSelected() ? file : new File(file.getParent(), "rotated_" + file.getName());
            d.save(out);
            status.setText(java.time.LocalTime.now().withNano(0) + " Rotated: " + out.getName());
            sp.setVisible(false);
            save.setVisible(false);
            f.revalidate();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(f, e);
        }
    }
}