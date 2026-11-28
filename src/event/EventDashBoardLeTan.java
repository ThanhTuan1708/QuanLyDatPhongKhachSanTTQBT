package event;


import ui.gui.GUI_CheckOut;
import ui.gui.GUI_CheckIn;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class EventDashBoardLeTan {

    public static void addStatBoxClickEvent(
            JPanel box,
            String type,
            Runnable callback
    ) {
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        box.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                if ("checkin".equalsIgnoreCase(type)) {
                    GUI_CheckIn gui =
                            new GUI_CheckIn(callback);
                    gui.setVisible(true);

                } else if ("checkout".equalsIgnoreCase(type)) {
                    GUI_CheckOut gui =
                            new GUI_CheckOut(callback);
                    gui.setVisible(true);
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                box.setBackground(box.getBackground().darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                box.setBackground(box.getBackground().brighter());
            }
        });
    }
}
