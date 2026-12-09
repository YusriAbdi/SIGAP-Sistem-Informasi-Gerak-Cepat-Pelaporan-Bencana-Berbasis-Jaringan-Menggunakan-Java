
package client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.StringSelection;

import static client.UITheme.*;

public final class ReportSuccessDialog {

    private ReportSuccessDialog() {
    }

    public static void show(Component parent, String reportCode) {

        Window owner = SwingUtilities.getWindowAncestor(parent);

        if (parent instanceof Window) {
            owner = (Window) parent;
        }

        JDialog dialog = new JDialog(
                owner,
                "Laporan Terkirim",
                Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setResizable(false);

        // Container utama
        JPanel root = new JPanel(new BorderLayout(0, 20));
        root.setBackground(SURFACE);
        root.setBorder(new EmptyBorder(24, 24, 24, 24));

        // =========================
        // HEADER
        // =========================

        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setOpaque(false);

        RoundedPanel iconBox = new RoundedPanel(
                12,
                SUCCESS_BG,
                SUCCESS_BORDER
        );

        iconBox.setPreferredSize(new Dimension(48, 48));
        iconBox.setLayout(new GridBagLayout());

        iconBox.add(new JLabel(
                new VectorIcon(
                        VectorIcon.Kind.CHECK,
                        24,
                        SUCCESS_FG
                )
        ));

        JPanel headerText = new JPanel();
        headerText.setOpaque(false);
        headerText.setLayout(
                new BoxLayout(headerText, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel("Laporan Terkirim");
        title.setFont(font(Font.BOLD, 18));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Laporan Anda berhasil dikirim kepada petugas."
        );

        subtitle.setFont(font(Font.PLAIN, 12));
        subtitle.setForeground(MUTED);

        headerText.add(title);
        headerText.add(Box.createVerticalStrut(6));
        headerText.add(subtitle);

        header.add(iconBox, BorderLayout.WEST);
        header.add(headerText, BorderLayout.CENTER);

        // =========================
        // KODE PELACAKAN
        // =========================

        RoundedPanel codePanel = new RoundedPanel(
                12,
                SUCCESS_BG,
                SUCCESS_BORDER
        );

        codePanel.setLayout(new BorderLayout(0, 10));
        codePanel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel codeLabel = new JLabel(
                "KODE PELACAKAN LAPORAN"
        );

        codeLabel.setFont(font(Font.BOLD, 11));
        codeLabel.setForeground(SUCCESS_FG);

        JLabel codeValue = new JLabel(reportCode);
        codeValue.setFont(mono(Font.BOLD, 24));
        codeValue.setForeground(SUCCESS_FG);

        ActionButton copyButton = new ActionButton(
                "Salin",
                ButtonVariant.SECONDARY
        );

        copyButton.addActionListener(e -> {

            try {
                StringSelection selection =
                        new StringSelection(reportCode);

                Toolkit.getDefaultToolkit()
                        .getSystemClipboard()
                        .setContents(selection, null);

                copyButton.setText("Tersalin!");

                Timer timer = new Timer(1800, event -> {
                    copyButton.setText("Salin");
                });

                timer.setRepeats(false);
                timer.start();

            } catch (IllegalStateException | SecurityException ex) {
                copyButton.setText("Gagal menyalin");
            }
        });

        JPanel codeRow = new JPanel(new BorderLayout(12, 0));
        codeRow.setOpaque(false);

        codeRow.add(codeValue, BorderLayout.CENTER);
        codeRow.add(copyButton, BorderLayout.EAST);

        codePanel.add(codeLabel, BorderLayout.NORTH);
        codePanel.add(codeRow, BorderLayout.CENTER);

        // =========================
        // INFORMASI TAMBAHAN
        // =========================

        JTextArea information = new JTextArea(
                "Simpan kode pelacakan ini untuk memantau "
                + "status laporan Anda."
        );

        information.setFont(font(Font.PLAIN, 12));
        information.setForeground(MUTED);
        information.setOpaque(false);
        information.setEditable(false);
        information.setFocusable(false);
        information.setLineWrap(true);
        information.setWrapStyleWord(true);
        information.setColumns(36);
        information.setRows(2);
        information.setBorder(null);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);

        content.add(codePanel, BorderLayout.NORTH);
        content.add(information, BorderLayout.CENTER);

        // =========================
        // FOOTER
        // =========================

        JPanel footer = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 0, 0)
        );

        footer.setOpaque(false);

        ActionButton finishButton = new ActionButton(
                "Selesai",
                ButtonVariant.PRIMARY
        );

        finishButton.addActionListener(e -> dialog.dispose());

        footer.add(finishButton);

        // =========================
        // MENAMPILKAN DIALOG
        // =========================

        root.add(header, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);

        dialog.setContentPane(root);

        dialog.getRootPane().setDefaultButton(finishButton);

        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        dialog.pack();

        dialog.setMinimumSize(
                new Dimension(480, dialog.getHeight())
        );

        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
