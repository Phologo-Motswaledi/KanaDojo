/*
Author:         Phologo Motswaledi
Date:           2026
Program Name:   KanaDojo
Class Name:     Main

Function:
 *  - Entry point of the KanaDojo application.
 *  - Loads and registers custom fonts.
 *  - Launches the main user interface (KanaDojoUI).
 */
package PM;

import PM.util.DialogUtils;
import java.awt.*;
import java.io.*;

public class Main {
    public static void main(String[] args) {
        // import custom fonts 
        try {
            Font comfortaaRegular = Font.createFont(Font.TRUETYPE_FONT, 
                KanaDojoUI.class.getResourceAsStream("/resources/fonts/Comfortaa-Regular.ttf")
            );
            Font comfortaaBold = Font.createFont(Font.TRUETYPE_FONT, 
                KanaDojoUI.class.getResourceAsStream("/resources/fonts/Comfortaa-Bold.ttf")
            );
            Font latoRegular = Font.createFont(Font.TRUETYPE_FONT, 
                KanaDojoUI.class.getResourceAsStream("/resources/fonts/Lato-Regular.ttf")
            );
            Font latoBold = Font.createFont(Font.TRUETYPE_FONT, 
                KanaDojoUI.class.getResourceAsStream("/resources/fonts/Lato-Bold.ttf")
            );
            Font latoBlack = Font.createFont(Font.TRUETYPE_FONT, 
                KanaDojoUI.class.getResourceAsStream("/resources/fonts/Lato-Black.ttf")
            );
            
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            ge.registerFont(comfortaaRegular);
            ge.registerFont(comfortaaBold);
            ge.registerFont(latoRegular);
            ge.registerFont(latoBold);
            ge.registerFont(latoBlack);
            
        } catch (FontFormatException | IOException ex) {
            DialogUtils.showError(ex);
        }

        KanaDojoUI ui = new KanaDojoUI(); 
        ui.setLocationRelativeTo(null);
        ui.pack();
        
        ui.setVisible(true);
    }
}
