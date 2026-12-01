/*
Author:         Phologo Motswaledi
Date:           2026
Program Name:   KanaDojo
Class Name:     KanaDojoUI

Function:
 *  - The KanaDojoUI class is the main user interface of KanaDojo.
 *  - It displays and manages screens such as Login, Sign-Up, Quiz, and Learning.
 *  - It collects user input, shows messages, and connects the visual interface
 *    to backend classes like UserManager and QuizManager.
 */
package PM;

import PM.user.*;
import PM.util.*;
import PM.quiz.*;
import PM.learning.*;
import PM.model.*;
import java.awt.*;
import java.util.*;
import javax.swing.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableModel;
import net.proteanit.sql.DbUtils;

public class KanaDojoUI extends javax.swing.JFrame {

    private UserManager userManager;
    private LearningManager learningManager;
    private QuizManager quizManager;

    private int learningIndex = 0;
    private int questionCount = 0;
    
    private static final String TICK_IMAGE = "/resources/Tick.png";
    private static final String CROSS_IMAGE = "/resources/Cross.png";
            
    public static final String CARD_LOGIN = "card1";
    public static final String CARD_SIGNUP = "card2";
    public static final String CARD_DASHBOARD = "card3";
    public static final String CARD_LEARNING = "card4";
    public static final String CARD_QUIZ = "card5";
    public static final String CARD_SCOREBOARD = "card6";
    public static final String CARD_SIGNOUT = "card7";
    public static final java.awt.Color RED = new java.awt.Color(255,102,102);
    public static final java.awt.Color GREEN = new java.awt.Color(153,255,153);
    
    public KanaDojoUI() {
        initComponents();
        userManager = new UserManager();
        learningManager = new LearningManager();
        quizManager = new QuizManager();
        
        // Assigns the main parent as this frame
        DialogUtils.setMainParent(this);

        // Make tooltips appear faster
        ToolTipManager.sharedInstance().setInitialDelay(100);
        
        // Enable focus on click for panels
        makePanelFocusableOnClick(pnlLogin);
        makePanelFocusableOnClick(pnlSignUp);
        makePanelFocusableOnClick(pnlLearning);
        makePanelFocusableOnClick(pnlQuiz);
        
        // Assigning keyboard shortcuts to buttons
        bindKeyToButton(btn_Login1, pnlLogin,"ENTER", "LoggingIn");
        bindKeyToButton(btn_SignUp2, pnlSignUp,"ENTER", "SigningUp");
        
        bindKeyToButton(btn_Learn, pnlDashboard,"L", "clickedLearn");
        bindKeyToButton(btn_Quiz, pnlDashboard,"Q", "clickedQuiz");
        bindKeyToButton(btn_SignOut, pnlDashboard, "E", "Exiting");
        bindKeyToButton(btn_Scoreboard, pnlDashboard, "S", "clickedScoreboard");
        bindKeyToButton(btn_Help, pnlDashboard, "H", "Help");
        
        bindKeyToButton(btn_Back1, pnlLearning, "B", "GoBack");
        bindKeyToButton(btn_Back2, pnlQuiz, "LEFT", "GoingBack");
        bindKeyToButton(btn_Back3, pnlScoreboard, "LEFT", "GoingBack");
        
        bindKeyToButton(btn_LearnPrevious, pnlLearning, "LEFT", "Prev");
        bindKeyToButton(btn_LearnNext, pnlLearning, "RIGHT", "Next");
        
        bindKeyToButton(btn_Submit, pnlQuiz, "ENTER", "SubmittingAnswer");
        bindKeyToButton(btn_NextQues, pnlQuiz, KeyEvent.VK_ENTER, InputEvent.SHIFT_DOWN_MASK, "NextAnswer");
        
        bindKeyToButton(btn_OptionA, pnlQuiz, "1", "OptionA");
        bindKeyToButton(btn_OptionB, pnlQuiz, "2", "OptionB");
        bindKeyToButton(btn_OptionC, pnlQuiz, "3", "OptionC");
        bindKeyToButton(btn_OptionD, pnlQuiz, "4", "OptionD");
        
        bindKeyToButton(btn_Play, pnlLearning, "P", "PlaySound");
        
        // Clicking Buttons with Click
        txf_QuizAnswer.addActionListener(e -> btn_Submit.doClick());
        txf_Name1.addActionListener(e -> txf_Surname1.requestFocusInWindow());
        txf_Name2.addActionListener(e -> txf_Surname2.requestFocusInWindow());
        txf_Surname1.addActionListener(e -> pwf_Login.requestFocusInWindow());
        txf_Surname2.addActionListener(e -> pwf_SignUp.requestFocusInWindow());
        pwf_Login.addActionListener(e -> btn_Login1.doClick());
        pwf_SignUp.addActionListener(e -> btn_SignUp2.doClick());
    }
    
    // ChatGPT created this method
    private void makePanelFocusableOnClick(JPanel panel) {
        panel.setFocusable(true);
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                panel.requestFocusInWindow();
            }
        });
    }
    
    // ChatGPT created this method
    private void bindKeyToButton(AbstractButton button, JPanel panel, String keyStroke, String actionName) {
        InputMap inputMap = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = panel.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(keyStroke), actionName);
        actionMap.put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                button.doClick();
            }
        });
    }
    
    // ChatGPT created this method
    private void bindKeyToButton(AbstractButton button, JPanel panel, int keyStroke, int modifiers, String actionName) {
        InputMap inputMap = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = panel.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(keyStroke, modifiers), actionName);
        actionMap.put(actionName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                button.doClick();
            }
        });
    }
    
    // ChatGPT created this method
    private void playCurrentHiraganaSound() {
        java.util.List<PM.model.Hiragana> all = learningManager.getAll();
        if (all.isEmpty()) 
            return;
        PM.model.Hiragana current = all.get(learningIndex);
        PM.util.AudioUtils.playFromResource(current.getAudioResourcePath());
    }
    
    private void showCard(String cardNum) {
        // Switch between JPanels in Card Layout
        CardLayout layout = (java.awt.CardLayout) this.getContentPane().getLayout();
        layout.show(this.getContentPane(), cardNum);
    }

    /**
     * This method is called from within the constructor to initialise the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnGroup = new javax.swing.ButtonGroup();
        pnlLogin = new javax.swing.JPanel();
        pnlContainer1 = new javax.swing.JPanel();
        lbl_Login1 = new javax.swing.JLabel();
        lbl_Name1 = new javax.swing.JLabel();
        txf_Name1 = new javax.swing.JTextField();
        lbl_Surname1 = new javax.swing.JLabel();
        txf_Surname1 = new javax.swing.JTextField();
        lbl_Password1 = new javax.swing.JLabel();
        pwf_Login = new javax.swing.JPasswordField();
        btn_Login1 = new javax.swing.JButton();
        lbl_Account1 = new javax.swing.JLabel();
        btn_SignUp1 = new javax.swing.JButton();
        lbl_WelcomeKanaDojoLogin = new javax.swing.JLabel();
        lbl_Background1 = new javax.swing.JLabel();
        pnlSignUp = new javax.swing.JPanel();
        pnlContainer2 = new javax.swing.JPanel();
        lbl_Login2 = new javax.swing.JLabel();
        lbl_Name2 = new javax.swing.JLabel();
        txf_Name2 = new javax.swing.JTextField();
        lbl_Surname2 = new javax.swing.JLabel();
        txf_Surname2 = new javax.swing.JTextField();
        lbl_Password2 = new javax.swing.JLabel();
        pwf_SignUp = new javax.swing.JPasswordField();
        btn_SignUp2 = new javax.swing.JButton();
        lbl_Account2 = new javax.swing.JLabel();
        btn_Login2 = new javax.swing.JButton();
        lbl_WelcomeKanaDojoSignUp = new javax.swing.JLabel();
        lbl_Background2 = new javax.swing.JLabel();
        pnlDashboard = new javax.swing.JPanel();
        lbl_text1 = new javax.swing.JLabel();
        lbl_Username = new javax.swing.JLabel();
        lbl_text2 = new javax.swing.JLabel();
        btn_Learn = new javax.swing.JButton();
        btn_Quiz = new javax.swing.JButton();
        btn_SignOut = new javax.swing.JButton();
        btn_Scoreboard = new javax.swing.JButton();
        btn_Help = new javax.swing.JButton();
        lbl_Dashboard = new javax.swing.JLabel();
        pnlLearning = new javax.swing.JPanel();
        btn_Play = new javax.swing.JButton();
        lbl_CurrentHiragana = new javax.swing.JLabel();
        lbl_Description = new javax.swing.JLabel();
        btn_LearnPrevious = new javax.swing.JButton();
        btn_LearnNext = new javax.swing.JButton();
        btn_Back1 = new javax.swing.JButton();
        lbl_LearnBackground = new javax.swing.JLabel();
        pnlQuiz = new javax.swing.JPanel();
        lbl_OptionA = new javax.swing.JLabel();
        lbl_OptionB = new javax.swing.JLabel();
        lbl_OptionC = new javax.swing.JLabel();
        lbl_OptionD = new javax.swing.JLabel();
        btn_OptionA = new javax.swing.JToggleButton();
        btn_OptionB = new javax.swing.JToggleButton();
        btn_OptionC = new javax.swing.JToggleButton();
        btn_OptionD = new javax.swing.JToggleButton();
        btn_Submit = new javax.swing.JButton();
        btn_NextQues = new javax.swing.JButton();
        lbl_QuizQuestionHiragana = new javax.swing.JLabel();
        lbl_QuizQuestion = new javax.swing.JLabel();
        lbl_tickOrCross = new javax.swing.JLabel();
        lbl_QuizAnswerFeedback = new javax.swing.JLabel();
        txf_QuizAnswer = new javax.swing.JTextField();
        btn_Back2 = new javax.swing.JButton();
        lbl_quizCount = new javax.swing.JLabel();
        lbl_QuizBackground = new javax.swing.JLabel();
        pnlScoreboard = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblScoreboard = new javax.swing.JTable();
        btn_Back3 = new javax.swing.JButton();
        lbl_Scoreboard = new javax.swing.JLabel();
        pnlSignOut = new javax.swing.JPanel();
        lbl_SignOut = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("KanaDojo!");
        setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        setLocationByPlatform(true);
        setMinimumSize(new java.awt.Dimension(1280, 840));
        setName("loginForm"); // NOI18N
        setResizable(false);
        setSize(new java.awt.Dimension(1280, 800));
        getContentPane().setLayout(new java.awt.CardLayout());

        pnlLogin.setBackground(new java.awt.Color(188, 211, 214));
        pnlLogin.setMinimumSize(new java.awt.Dimension(1280, 800));
        pnlLogin.setLayout(null);

        pnlContainer1.setOpaque(false);

        lbl_Login1.setFont(new java.awt.Font("Times New Roman", 1, 70)); // NOI18N
        lbl_Login1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_Login1.setText("LOGIN");

        lbl_Name1.setFont(new java.awt.Font("Arial", 0, 25)); // NOI18N
        lbl_Name1.setText("Name:");

        txf_Name1.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txf_Name1.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(171, 173, 179)), javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 0)));
        txf_Name1.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        txf_Name1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txf_Name1ActionPerformed(evt);
            }
        });

        lbl_Surname1.setFont(new java.awt.Font("Arial", 0, 25)); // NOI18N
        lbl_Surname1.setText("Surname:");

        txf_Surname1.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txf_Surname1.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(171, 173, 179)), javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 0)));
        txf_Surname1.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        txf_Surname1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txf_Surname1ActionPerformed(evt);
            }
        });

        lbl_Password1.setFont(new java.awt.Font("Arial", 0, 25)); // NOI18N
        lbl_Password1.setText("Password:");

        pwf_Login.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(171, 173, 179)), javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 0)));
        pwf_Login.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pwf_LoginActionPerformed(evt);
            }
        });

        btn_Login1.setBackground(new java.awt.Color(63, 134, 128));
        btn_Login1.setFont(new java.awt.Font("Tahoma", 0, 28)); // NOI18N
        btn_Login1.setForeground(new java.awt.Color(255, 255, 255));
        btn_Login1.setText("Login");
        btn_Login1.setToolTipText("You can press Enter to use this button.");
        btn_Login1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_Login1ActionPerformed(evt);
            }
        });

        lbl_Account1.setFont(new java.awt.Font("Tahoma", 0, 22)); // NOI18N
        lbl_Account1.setText("I don't have an account");
        lbl_Account1.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        btn_SignUp1.setBackground(new java.awt.Color(255, 255, 255));
        btn_SignUp1.setFont(new java.awt.Font("Tahoma", 0, 28)); // NOI18N
        btn_SignUp1.setForeground(new java.awt.Color(173, 82, 90));
        btn_SignUp1.setText("Sign Up");
        btn_SignUp1.setActionCommand("2");
        btn_SignUp1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_SignUp1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlContainer1Layout = new javax.swing.GroupLayout(pnlContainer1);
        pnlContainer1.setLayout(pnlContainer1Layout);
        pnlContainer1Layout.setHorizontalGroup(
            pnlContainer1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContainer1Layout.createSequentialGroup()
                .addGroup(pnlContainer1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbl_Login1, javax.swing.GroupLayout.PREFERRED_SIZE, 640, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlContainer1Layout.createSequentialGroup()
                        .addGap(71, 71, 71)
                        .addGroup(pnlContainer1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(lbl_Password1, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(pnlContainer1Layout.createSequentialGroup()
                                .addComponent(lbl_Account1)
                                .addGap(35, 35, 35)
                                .addComponent(btn_SignUp1))
                            .addComponent(btn_Login1, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txf_Surname1, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE)
                            .addComponent(lbl_Surname1, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txf_Name1, javax.swing.GroupLayout.DEFAULT_SIZE, 500, Short.MAX_VALUE)
                            .addComponent(lbl_Name1, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(pwf_Login))))
                .addGap(63, 63, 63))
        );
        pnlContainer1Layout.setVerticalGroup(
            pnlContainer1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContainer1Layout.createSequentialGroup()
                .addGap(46, 46, 46)
                .addComponent(lbl_Login1, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(49, 49, 49)
                .addComponent(lbl_Name1, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(9, 9, 9)
                .addComponent(txf_Name1, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(lbl_Surname1, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(9, 9, 9)
                .addComponent(txf_Surname1, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(lbl_Password1, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(9, 9, 9)
                .addComponent(pwf_Login, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(btn_Login1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 57, Short.MAX_VALUE)
                .addGroup(pnlContainer1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbl_Account1, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_SignUp1))
                .addGap(49, 49, 49))
        );

        pnlLogin.add(pnlContainer1);
        pnlContainer1.setBounds(640, 0, 640, 800);

        lbl_WelcomeKanaDojoLogin.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/WelcomeKanaDojoLogin.png"))); // NOI18N
        pnlLogin.add(lbl_WelcomeKanaDojoLogin);
        lbl_WelcomeKanaDojoLogin.setBounds(0, 0, 640, 800);

        lbl_Background1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/Login Background.png"))); // NOI18N
        pnlLogin.add(lbl_Background1);
        lbl_Background1.setBounds(640, 0, 640, 800);

        getContentPane().add(pnlLogin, "card1");

        pnlSignUp.setMinimumSize(new java.awt.Dimension(1280, 800));
        pnlSignUp.setLayout(null);

        pnlContainer2.setOpaque(false);

        lbl_Login2.setFont(new java.awt.Font("Perpetua Titling MT", 1, 60)); // NOI18N
        lbl_Login2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_Login2.setText("Sign up");

        lbl_Name2.setFont(new java.awt.Font("Arial", 0, 25)); // NOI18N
        lbl_Name2.setText("Name:");

        txf_Name2.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txf_Name2.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(171, 173, 179)), javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 0)));
        txf_Name2.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        txf_Name2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txf_Name2ActionPerformed(evt);
            }
        });

        lbl_Surname2.setFont(new java.awt.Font("Arial", 0, 25)); // NOI18N
        lbl_Surname2.setText("Surname:");

        txf_Surname2.setFont(new java.awt.Font("Tahoma", 0, 24)); // NOI18N
        txf_Surname2.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(171, 173, 179)), javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 0)));
        txf_Surname2.setCursor(new java.awt.Cursor(java.awt.Cursor.TEXT_CURSOR));
        txf_Surname2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txf_Surname2ActionPerformed(evt);
            }
        });

        lbl_Password2.setFont(new java.awt.Font("Arial", 0, 25)); // NOI18N
        lbl_Password2.setText("Create a password:");

        pwf_SignUp.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(171, 173, 179)), javax.swing.BorderFactory.createEmptyBorder(0, 8, 0, 0)));
        pwf_SignUp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pwf_SignUpActionPerformed(evt);
            }
        });

        btn_SignUp2.setBackground(new java.awt.Color(134, 63, 69));
        btn_SignUp2.setFont(new java.awt.Font("Tahoma", 0, 28)); // NOI18N
        btn_SignUp2.setForeground(new java.awt.Color(255, 255, 255));
        btn_SignUp2.setText("Sign Up");
        btn_SignUp2.setToolTipText("You can press Enter to use this button.");
        btn_SignUp2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_SignUp2ActionPerformed(evt);
            }
        });

        lbl_Account2.setFont(new java.awt.Font("Tahoma", 0, 22)); // NOI18N
        lbl_Account2.setText("I have an account");
        lbl_Account2.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));

        btn_Login2.setBackground(new java.awt.Color(255, 255, 255));
        btn_Login2.setFont(new java.awt.Font("Tahoma", 0, 28)); // NOI18N
        btn_Login2.setForeground(new java.awt.Color(82, 173, 165));
        btn_Login2.setText("Login");
        btn_Login2.setActionCommand("1");
        btn_Login2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_SignUp1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnlContainer2Layout = new javax.swing.GroupLayout(pnlContainer2);
        pnlContainer2.setLayout(pnlContainer2Layout);
        pnlContainer2Layout.setHorizontalGroup(
            pnlContainer2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContainer2Layout.createSequentialGroup()
                .addGroup(pnlContainer2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbl_Login2, javax.swing.GroupLayout.PREFERRED_SIZE, 640, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnlContainer2Layout.createSequentialGroup()
                        .addGap(71, 71, 71)
                        .addGroup(pnlContainer2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(pnlContainer2Layout.createSequentialGroup()
                                .addComponent(lbl_Account2)
                                .addGap(35, 35, 35)
                                .addComponent(btn_Login2))
                            .addComponent(pwf_SignUp, javax.swing.GroupLayout.PREFERRED_SIZE, 510, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btn_SignUp2)
                            .addComponent(txf_Name2, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbl_Name2, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txf_Surname2, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbl_Surname2, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(lbl_Password2, javax.swing.GroupLayout.PREFERRED_SIZE, 278, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(63, 63, 63))
        );
        pnlContainer2Layout.setVerticalGroup(
            pnlContainer2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContainer2Layout.createSequentialGroup()
                .addGap(46, 46, 46)
                .addComponent(lbl_Login2, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(49, 49, 49)
                .addComponent(lbl_Name2, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(9, 9, 9)
                .addComponent(txf_Name2, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(lbl_Surname2, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(9, 9, 9)
                .addComponent(txf_Surname2, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(lbl_Password2, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(9, 9, 9)
                .addComponent(pwf_SignUp, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(34, 34, 34)
                .addComponent(btn_SignUp2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 57, Short.MAX_VALUE)
                .addGroup(pnlContainer2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbl_Account2, javax.swing.GroupLayout.PREFERRED_SIZE, 43, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_Login2))
                .addGap(49, 49, 49))
        );

        pnlSignUp.add(pnlContainer2);
        pnlContainer2.setBounds(640, 0, 640, 800);

        lbl_WelcomeKanaDojoSignUp.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/WelcomeKanaDojoSignUp.png"))); // NOI18N
        pnlSignUp.add(lbl_WelcomeKanaDojoSignUp);
        lbl_WelcomeKanaDojoSignUp.setBounds(0, 0, 640, 800);

        lbl_Background2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/SignUp Background.png"))); // NOI18N
        pnlSignUp.add(lbl_Background2);
        lbl_Background2.setBounds(640, 0, 640, 800);

        getContentPane().add(pnlSignUp, "card2");

        pnlDashboard.setMinimumSize(new java.awt.Dimension(1280, 800));
        pnlDashboard.setLayout(null);

        lbl_text1.setFont(new Font("Comfortaa", Font.BOLD, 35));
        lbl_text1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_text1.setText("Hello");
        pnlDashboard.add(lbl_text1);
        lbl_text1.setBounds(990, 200, 250, 50);

        lbl_Username.setFont(new Font("Comfortaa", Font.BOLD, 35));
        lbl_Username.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_Username.setText("UserName");
        pnlDashboard.add(lbl_Username);
        lbl_Username.setBounds(970, 240, 290, 70);

        lbl_text2.setFont(new Font("Lato", Font.BOLD, 20));
        lbl_text2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_text2.setText("What do you want to do?");
        pnlDashboard.add(lbl_text2);
        lbl_text2.setBounds(1000, 290, 230, 70);

        btn_Learn.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/LearnButton.png"))); // NOI18N
        btn_Learn.setToolTipText("Press L to use this button.");
        btn_Learn.setBorderPainted(false);
        btn_Learn.setContentAreaFilled(false);
        btn_Learn.setFocusPainted(false);
        btn_Learn.setMaximumSize(new java.awt.Dimension(300, 150));
        btn_Learn.setMinimumSize(new java.awt.Dimension(300, 150));
        btn_Learn.setPreferredSize(new java.awt.Dimension(300, 150));
        btn_Learn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_LearnActionPerformed(evt);
            }
        });
        pnlDashboard.add(btn_Learn);
        btn_Learn.setBounds(80, 410, 290, 160);

        btn_Quiz.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/QuizButton.png"))); // NOI18N
        btn_Quiz.setToolTipText("Press Q to use this button.");
        btn_Quiz.setBorderPainted(false);
        btn_Quiz.setContentAreaFilled(false);
        btn_Quiz.setFocusPainted(false);
        btn_Quiz.setMaximumSize(new java.awt.Dimension(300, 150));
        btn_Quiz.setMinimumSize(new java.awt.Dimension(300, 150));
        btn_Quiz.setPreferredSize(new java.awt.Dimension(300, 150));
        btn_Quiz.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_QuizActionPerformed(evt);
            }
        });
        pnlDashboard.add(btn_Quiz);
        btn_Quiz.setBounds(80, 570, 290, 160);

        btn_SignOut.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/SignOutButton.png"))); // NOI18N
        btn_SignOut.setToolTipText("Press E to use this button.");
        btn_SignOut.setBorderPainted(false);
        btn_SignOut.setContentAreaFilled(false);
        btn_SignOut.setFocusPainted(false);
        btn_SignOut.setMaximumSize(new java.awt.Dimension(300, 150));
        btn_SignOut.setMinimumSize(new java.awt.Dimension(300, 150));
        btn_SignOut.setPreferredSize(new java.awt.Dimension(300, 150));
        btn_SignOut.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_SignOutActionPerformed(evt);
            }
        });
        pnlDashboard.add(btn_SignOut);
        btn_SignOut.setBounds(990, 670, 280, 100);

        btn_Scoreboard.setToolTipText("Press S to click this button.");
        btn_Scoreboard.setBorderPainted(false);
        btn_Scoreboard.setContentAreaFilled(false);
        btn_Scoreboard.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_ScoreboardActionPerformed(evt);
            }
        });
        pnlDashboard.add(btn_Scoreboard);
        btn_Scoreboard.setBounds(10, 220, 270, 160);

        btn_Help.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/Help.png"))); // NOI18N
        btn_Help.setToolTipText("Press H to click this button.");
        btn_Help.setBorderPainted(false);
        btn_Help.setContentAreaFilled(false);
        btn_Help.setFocusPainted(false);
        btn_Help.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_HelpActionPerformed(evt);
            }
        });
        pnlDashboard.add(btn_Help);
        btn_Help.setBounds(1150, 40, 100, 80);

        lbl_Dashboard.setBackground(new java.awt.Color(153, 255, 153));
        lbl_Dashboard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/Dashboard.png"))); // NOI18N
        lbl_Dashboard.setText("Hello");
        lbl_Dashboard.setMaximumSize(new java.awt.Dimension(1280, 800));
        lbl_Dashboard.setMinimumSize(new java.awt.Dimension(1280, 800));
        lbl_Dashboard.setPreferredSize(new java.awt.Dimension(1280, 800));
        pnlDashboard.add(lbl_Dashboard);
        lbl_Dashboard.setBounds(0, 0, 1280, 800);

        getContentPane().add(pnlDashboard, "card3");

        pnlLearning.setMinimumSize(new java.awt.Dimension(1280, 800));
        pnlLearning.setLayout(null);

        btn_Play.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/PlayButton.png"))); // NOI18N
        btn_Play.setToolTipText("Play sound (press P)");
        btn_Play.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_PlayActionPerformed(evt);
            }
        });
        pnlLearning.add(btn_Play);
        btn_Play.setBounds(743, 490, 80, 70);

        lbl_CurrentHiragana.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/hiragana/image/background/a.png"))); // NOI18N
        pnlLearning.add(lbl_CurrentHiragana);
        lbl_CurrentHiragana.setBounds(440, 170, 400, 400);

        lbl_Description.setBackground(new java.awt.Color(224, 179, 107));
        lbl_Description.setFont(new Font("Lato Black", Font.BOLD, 40));
        lbl_Description.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_Description.setText("a");
        lbl_Description.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 7));
        lbl_Description.setOpaque(true);
        pnlLearning.add(lbl_Description);
        lbl_Description.setBounds(520, 590, 230, 100);

        btn_LearnPrevious.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/PreviousButton.png"))); // NOI18N
        btn_LearnPrevious.setToolTipText("Previous Hiragana (press ← arrow key)");
        btn_LearnPrevious.setActionCommand("1");
        btn_LearnPrevious.setBorderPainted(false);
        btn_LearnPrevious.setContentAreaFilled(false);
        btn_LearnPrevious.setFocusPainted(false);
        btn_LearnPrevious.setMaximumSize(new java.awt.Dimension(300, 150));
        btn_LearnPrevious.setMinimumSize(new java.awt.Dimension(300, 150));
        btn_LearnPrevious.setPreferredSize(new java.awt.Dimension(300, 150));
        btn_LearnPrevious.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_LearnPreviousActionPerformed(evt);
            }
        });
        pnlLearning.add(btn_LearnPrevious);
        btn_LearnPrevious.setBounds(70, 600, 300, 130);

        btn_LearnNext.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/NextButton.png"))); // NOI18N
        btn_LearnNext.setToolTipText("Next Hiragana (press → arrow key)");
        btn_LearnNext.setActionCommand("1");
        btn_LearnNext.setBorderPainted(false);
        btn_LearnNext.setContentAreaFilled(false);
        btn_LearnNext.setFocusPainted(false);
        btn_LearnNext.setMaximumSize(new java.awt.Dimension(300, 150));
        btn_LearnNext.setMinimumSize(new java.awt.Dimension(300, 150));
        btn_LearnNext.setPreferredSize(new java.awt.Dimension(300, 150));
        btn_LearnNext.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_LearnNextActionPerformed(evt);
            }
        });
        pnlLearning.add(btn_LearnNext);
        btn_LearnNext.setBounds(910, 600, 300, 130);

        btn_Back1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/BackButton.png"))); // NOI18N
        btn_Back1.setToolTipText("Press B to use this button.");
        btn_Back1.setActionCommand("1");
        btn_Back1.setBorderPainted(false);
        btn_Back1.setContentAreaFilled(false);
        btn_Back1.setFocusPainted(false);
        btn_Back1.setMaximumSize(new java.awt.Dimension(300, 150));
        btn_Back1.setMinimumSize(new java.awt.Dimension(300, 150));
        btn_Back1.setPreferredSize(new java.awt.Dimension(300, 150));
        btn_Back1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_Back1ActionPerformed(evt);
            }
        });
        pnlLearning.add(btn_Back1);
        btn_Back1.setBounds(0, 10, 250, 100);

        lbl_LearnBackground.setBackground(new java.awt.Color(153, 255, 153));
        lbl_LearnBackground.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/Learning Background.png"))); // NOI18N
        pnlLearning.add(lbl_LearnBackground);
        lbl_LearnBackground.setBounds(0, 0, 1280, 800);

        getContentPane().add(pnlLearning, "card4");

        pnlQuiz.setBackground(new java.awt.Color(255, 255, 255));
        pnlQuiz.setMinimumSize(new java.awt.Dimension(1280, 800));
        pnlQuiz.setLayout(null);

        lbl_OptionA.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 5));
        lbl_OptionA.setOpaque(true);
        pnlQuiz.add(lbl_OptionA);
        lbl_OptionA.setBounds(354, 360, 140, 140);
        lbl_OptionA.getAccessibleContext().setAccessibleName("A");
        lbl_OptionA.getAccessibleContext().setAccessibleDescription("");

        lbl_OptionB.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 5));
        lbl_OptionB.setOpaque(true);
        pnlQuiz.add(lbl_OptionB);
        lbl_OptionB.setBounds(510, 360, 140, 140);
        lbl_OptionB.getAccessibleContext().setAccessibleName("B");
        lbl_OptionB.getAccessibleContext().setAccessibleDescription("");

        lbl_OptionC.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 5));
        lbl_OptionC.setOpaque(true);
        pnlQuiz.add(lbl_OptionC);
        lbl_OptionC.setBounds(668, 360, 140, 140);
        lbl_OptionC.getAccessibleContext().setAccessibleName("C");
        lbl_OptionC.getAccessibleContext().setAccessibleDescription("");

        lbl_OptionD.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 5));
        lbl_OptionD.setOpaque(true);
        pnlQuiz.add(lbl_OptionD);
        lbl_OptionD.setBounds(824, 360, 140, 140);
        lbl_OptionD.getAccessibleContext().setAccessibleName("D");
        lbl_OptionD.getAccessibleContext().setAccessibleDescription("");

        btn_OptionA.setBackground(new java.awt.Color(255, 255, 255));
        btnGroup.add(btn_OptionA);
        btn_OptionA.setToolTipText("");
        btn_OptionA.setActionCommand("A");
        btn_OptionA.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 5));
        btn_OptionA.setOpaque(true);
        btn_OptionA.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_OptionAActionPerformed(evt);
            }
        });
        pnlQuiz.add(btn_OptionA);
        btn_OptionA.setBounds(354, 360, 140, 140);

        btn_OptionB.setBackground(new java.awt.Color(255, 255, 255));
        btnGroup.add(btn_OptionB);
        btn_OptionB.setToolTipText("");
        btn_OptionB.setActionCommand("B");
        btn_OptionB.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 5));
        btn_OptionB.setOpaque(true);
        btn_OptionB.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_OptionBActionPerformed(evt);
            }
        });
        pnlQuiz.add(btn_OptionB);
        btn_OptionB.setBounds(510, 360, 140, 140);

        btn_OptionC.setBackground(new java.awt.Color(255, 255, 255));
        btnGroup.add(btn_OptionC);
        btn_OptionC.setToolTipText("");
        btn_OptionC.setActionCommand("C");
        btn_OptionC.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 5));
        btn_OptionC.setOpaque(true);
        btn_OptionC.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_OptionCActionPerformed(evt);
            }
        });
        pnlQuiz.add(btn_OptionC);
        btn_OptionC.setBounds(668, 360, 140, 140);

        btn_OptionD.setBackground(new java.awt.Color(255, 255, 255));
        btnGroup.add(btn_OptionD);
        btn_OptionD.setToolTipText("");
        btn_OptionD.setActionCommand("D");
        btn_OptionD.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0), 5));
        btn_OptionD.setOpaque(true);
        btn_OptionD.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_OptionDActionPerformed(evt);
            }
        });
        pnlQuiz.add(btn_OptionD);
        btn_OptionD.setBounds(824, 360, 140, 140);

        btn_Submit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/SubmitButton.png"))); // NOI18N
        btn_Submit.setToolTipText("Press  ENTER  to use this button.");
        btn_Submit.setBorderPainted(false);
        btn_Submit.setContentAreaFilled(false);
        btn_Submit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_SubmitActionPerformed(evt);
            }
        });
        pnlQuiz.add(btn_Submit);
        btn_Submit.setBounds(510, 650, 280, 110);

        btn_NextQues.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/NextButton.png"))); // NOI18N
        btn_NextQues.setToolTipText("Press  SHIFT + ENTER   to use this button.");
        btn_NextQues.setBorderPainted(false);
        btn_NextQues.setContentAreaFilled(false);
        btn_NextQues.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_NextQuesActionPerformed(evt);
            }
        });
        pnlQuiz.add(btn_NextQues);
        btn_NextQues.setBounds(510, 650, 280, 120);

        lbl_QuizQuestionHiragana.setBackground(new java.awt.Color(250, 193, 117));
        lbl_QuizQuestionHiragana.setText("lbl_");
        lbl_QuizQuestionHiragana.setOpaque(true);
        pnlQuiz.add(lbl_QuizQuestionHiragana);
        lbl_QuizQuestionHiragana.setBounds(510, 250, 280, 280);

        lbl_QuizQuestion.setBackground(new java.awt.Color(81, 41, 3));
        lbl_QuizQuestion.setFont(new Font("Lato", Font.BOLD, 38));
        lbl_QuizQuestion.setForeground(new java.awt.Color(255, 255, 255));
        lbl_QuizQuestion.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_QuizQuestion.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        lbl_QuizQuestion.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 5), javax.swing.BorderFactory.createEmptyBorder(15, 10, 15, 10)));
        lbl_QuizQuestion.setOpaque(true);
        pnlQuiz.add(lbl_QuizQuestion);
        lbl_QuizQuestion.setBounds(310, 170, 690, 380);

        lbl_tickOrCross.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/Tick.png"))); // NOI18N
        lbl_tickOrCross.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 8, 1, 1));
        pnlQuiz.add(lbl_tickOrCross);
        lbl_tickOrCross.setBounds(420, 570, 60, 60);

        lbl_QuizAnswerFeedback.setBackground(new java.awt.Color(255, 255, 255));
        lbl_QuizAnswerFeedback.setFont(new Font("Lato", Font.PLAIN, 25));
        lbl_QuizAnswerFeedback.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_QuizAnswerFeedback.setText("a");
        lbl_QuizAnswerFeedback.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(255, 255, 255), 3), javax.swing.BorderFactory.createEmptyBorder(1, 70, 1, 1)));
        lbl_QuizAnswerFeedback.setOpaque(true);
        lbl_QuizAnswerFeedback.setPreferredSize(new java.awt.Dimension(250, 60));
        pnlQuiz.add(lbl_QuizAnswerFeedback);
        lbl_QuizAnswerFeedback.setBounds(421, 570, 470, 60);

        txf_QuizAnswer.setFont(new Font("Lato Black", Font.BOLD, 25));
        txf_QuizAnswer.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        txf_QuizAnswer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txf_QuizAnswerActionPerformed(evt);
            }
        });
        pnlQuiz.add(txf_QuizAnswer);
        txf_QuizAnswer.setBounds(490, 570, 320, 60);

        btn_Back2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/BackButton.png"))); // NOI18N
        btn_Back2.setToolTipText("Go Back (press ← arrow key)");
        btn_Back2.setActionCommand("2");
        btn_Back2.setBorderPainted(false);
        btn_Back2.setContentAreaFilled(false);
        btn_Back2.setFocusPainted(false);
        btn_Back2.setMaximumSize(new java.awt.Dimension(300, 150));
        btn_Back2.setMinimumSize(new java.awt.Dimension(300, 150));
        btn_Back2.setPreferredSize(new java.awt.Dimension(300, 150));
        btn_Back2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_Back1ActionPerformed(evt);
            }
        });
        pnlQuiz.add(btn_Back2);
        btn_Back2.setBounds(0, 10, 250, 100);

        lbl_quizCount.setFont(new Font("Comfortaa", Font.BOLD, 70));
        lbl_quizCount.setForeground(new java.awt.Color(255, 251, 234));
        lbl_quizCount.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pnlQuiz.add(lbl_quizCount);
        lbl_quizCount.setBounds(41, 230, 90, 90);

        lbl_QuizBackground.setBackground(new java.awt.Color(153, 255, 153));
        lbl_QuizBackground.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/Quiz Background.png"))); // NOI18N
        pnlQuiz.add(lbl_QuizBackground);
        lbl_QuizBackground.setBounds(0, 0, 1280, 800);

        getContentPane().add(pnlQuiz, "card5");

        pnlScoreboard.setMinimumSize(new java.awt.Dimension(1280, 800));
        pnlScoreboard.setLayout(null);

        tblScoreboard.setAutoCreateRowSorter(true);
        tblScoreboard.setFont(new Font("Lato Black", Font.PLAIN, 16));
        tblScoreboard.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "Pos", "Name", "Surname", "Correct Answers", "Accuracy"
            }
        ));
        tblScoreboard.setEnabled(false);
        tblScoreboard.setPreferredSize(new java.awt.Dimension(375, 800));
        tblScoreboard.setRowHeight(40);
        tblScoreboard.setRowMargin(0);
        tblScoreboard.setUpdateSelectionOnSort(false);
        jScrollPane1.setViewportView(tblScoreboard);

        pnlScoreboard.add(jScrollPane1);
        jScrollPane1.setBounds(65, 167, 1150, 612);

        btn_Back3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/BackButton.png"))); // NOI18N
        btn_Back3.setToolTipText("Press B to use this button.");
        btn_Back3.setActionCommand("1");
        btn_Back3.setBorderPainted(false);
        btn_Back3.setContentAreaFilled(false);
        btn_Back3.setFocusPainted(false);
        btn_Back3.setMaximumSize(new java.awt.Dimension(300, 150));
        btn_Back3.setMinimumSize(new java.awt.Dimension(300, 150));
        btn_Back3.setPreferredSize(new java.awt.Dimension(300, 150));
        btn_Back3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_Back1ActionPerformed(evt);
            }
        });
        pnlScoreboard.add(btn_Back3);
        btn_Back3.setBounds(0, 10, 250, 100);

        lbl_Scoreboard.setBackground(new java.awt.Color(153, 255, 153));
        lbl_Scoreboard.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/Scoreboard Background.png"))); // NOI18N
        pnlScoreboard.add(lbl_Scoreboard);
        lbl_Scoreboard.setBounds(0, 0, 1280, 800);

        getContentPane().add(pnlScoreboard, "card6");

        pnlSignOut.setBackground(new java.awt.Color(255, 255, 255));
        pnlSignOut.setMinimumSize(new java.awt.Dimension(1280, 800));
        pnlSignOut.setLayout(null);

        lbl_SignOut.setBackground(new java.awt.Color(153, 255, 153));
        lbl_SignOut.setIcon(new javax.swing.ImageIcon(getClass().getResource("/resources/SignedOut Background.png"))); // NOI18N
        pnlSignOut.add(lbl_SignOut);
        lbl_SignOut.setBounds(0, 0, 1280, 800);

        getContentPane().add(pnlSignOut, "card7");
    }// </editor-fold>//GEN-END:initComponents

    private void txf_Surname1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txf_Surname1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txf_Surname1ActionPerformed

    private void txf_Name1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txf_Name1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txf_Name1ActionPerformed

    private void pwf_LoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pwf_LoginActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_pwf_LoginActionPerformed

    private void btn_SignUp1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_SignUp1ActionPerformed
        showCard("card" + evt.getActionCommand());
        txf_Name1.setText("");
        txf_Surname1.setText("");
        pwf_Login.setText("");
        txf_Name2.setText("");
        txf_Surname2.setText("");
        pwf_SignUp.setText("");
    }//GEN-LAST:event_btn_SignUp1ActionPerformed

    private void txf_Name2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txf_Name2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txf_Name2ActionPerformed

    private void txf_Surname2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txf_Surname2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txf_Surname2ActionPerformed

    private void pwf_SignUpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pwf_SignUpActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_pwf_SignUpActionPerformed

    private void btn_SignUp2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_SignUp2ActionPerformed
        String name = txf_Name2.getText();
        String surname = txf_Surname2.getText();
        String password = new String(pwf_SignUp.getPassword());

        boolean success = userManager.registerUser(name, surname, password);
        if (success) {
            txf_Name2.setText("");
            txf_Surname2.setText("");
            pwf_SignUp.setText("");
            txf_Name1.setText("");
            txf_Surname1.setText("");
            pwf_Login.setText("");
            showCard(CARD_LOGIN);
        }
    }//GEN-LAST:event_btn_SignUp2ActionPerformed

    private void btn_Login1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_Login1ActionPerformed
        String name = txf_Name1.getText();
        String surname = txf_Surname1.getText();
        String password = new String(pwf_Login.getPassword());

        boolean success = userManager.authenticateUser(name, surname, password);
        if (success) {
            txf_Name1.setText("");
            txf_Surname1.setText("");
            pwf_Login.setText("");
            showCard(CARD_DASHBOARD);
            lbl_Username.setText(userManager.getCurrentUser().getName());
        }


    }//GEN-LAST:event_btn_Login1ActionPerformed

    private void btn_LearnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_LearnActionPerformed
        showCard(CARD_LEARNING);

        // Show first Hiragana from learning manager
        java.util.List<Hiragana> all = learningManager.getAll();
        if (!all.isEmpty()) {
            Hiragana first = all.get(0);
            lbl_CurrentHiragana.setIcon(new ImageIcon(getClass().getResource(first.getImageFilePath())));
            lbl_Description.setText(first.getRomanji());
            lbl_Description.setVisible(true);
            lbl_CurrentHiragana.setVisible(true);
        }
    }//GEN-LAST:event_btn_LearnActionPerformed

    private void btn_SignOutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_SignOutActionPerformed
        showCard(CARD_SIGNOUT);
        java.util.Timer timer = new java.util.Timer();
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                showCard(CARD_LOGIN);
            }
        };

        timer.schedule(task, 4000);

    }//GEN-LAST:event_btn_SignOutActionPerformed

    private void btn_QuizActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_QuizActionPerformed
        quizManager.startNewQuiz();
        showCard(CARD_QUIZ);
        questionCount = 0;
        loadNextQuizQuestion();
    }//GEN-LAST:event_btn_QuizActionPerformed

    private void loadNextQuizQuestion() {
        if (quizManager.hasNextQuestion()) {
            HiraganaQuestion currentQuestion = quizManager.getNextQuestion();
            lbl_QuizQuestion.setText(currentQuestion.getQuestionText());
            questionCount++;
            lbl_quizCount.setText("" + questionCount);
            
            lbl_QuizAnswerFeedback.setVisible(false);
            lbl_tickOrCross.setVisible(false);
            txf_QuizAnswer.setText("");
            txf_QuizAnswer.setBorder(null);
            
            btn_Submit.setEnabled(true);
            btn_NextQues.setEnabled(false);
            
            JLabel[] labels = {lbl_OptionA, lbl_OptionB, lbl_OptionC, lbl_OptionD};
            for (int i = 0; i < labels.length; i++)
                labels[i].setVisible(false);
            
            if (currentQuestion.isMultipleChoice()) {
                // Hide typing field
                txf_QuizAnswer.setVisible(false);
                btn_Submit.setLocation(520, 580);
                btn_NextQues.setLocation(520, 580);
                btn_Submit.setVisible(true);
                btn_NextQues.setVisible(false);
                lbl_QuizQuestionHiragana.setVisible(false);
                
                
                
                // Show multiple choice buttons
                Hiragana[] options = currentQuestion.getOptions();
                JToggleButton[] buttons = {btn_OptionA, btn_OptionB, btn_OptionC, btn_OptionD};
                btnGroup.clearSelection();
                for (int i = 0; i < buttons.length; i++) {
                    buttons[i].setIcon( new ImageIcon(new ImageIcon(
                            getClass().getResource(options[i].getImageFileTransBackPath())).
                            getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH) ));
                    buttons[i].setEnabled(true);
                    buttons[i].setVisible(true);
                }
                
            } else {
                lbl_QuizQuestionHiragana.setIcon( new ImageIcon(new ImageIcon( getClass()
                    .getResource(currentQuestion.getCorrectHiragana()
                    .getImageFileTransBackPath())).getImage().getScaledInstance(280, 280, Image.SCALE_SMOOTH) ));
                // Hide multiple choice buttons
                btn_OptionA.setVisible(false);
                btn_OptionB.setVisible(false);
                btn_OptionC.setVisible(false);
                btn_OptionD.setVisible(false);
                
                // Show typing field
                txf_QuizAnswer.setText("");
                txf_QuizAnswer.setVisible(true);
                txf_QuizAnswer.requestFocusInWindow();
                btn_Submit.setLocation(510, 650);
                btn_NextQues.setLocation(510, 650);
                btn_Submit.setVisible(true);
                btn_NextQues.setVisible(false);
                lbl_QuizQuestionHiragana.setVisible(true);
            }
            
        } else {
            DialogUtils.showInfo("Quiz finished!", "Score: " + quizManager.getScore() + "/" + quizManager.getTotalQuestions(),"/resources/Quiz Done.png",new Color(248, 212, 14)); // Colour: Gold
            userManager.updateUserScore(quizManager.getScore());
            showCard(CARD_DASHBOARD);
        }
    }

    private void btn_Back1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_Back1ActionPerformed
        String message;
        if (evt.getActionCommand().equals("2")) {
            message = "Are you sure you want to go back?\nYou will LOSE ALL YOUR PROGRESS!";
        } else {
            message = "Are you sure you want to go back?";
        }
        if (DialogUtils.showConfirm(message)) {
            showCard(CARD_DASHBOARD);
            if (evt.getActionCommand().equals("1"))
                learningIndex = 0;   
        }
    }//GEN-LAST:event_btn_Back1ActionPerformed

    private void btn_LearnPreviousActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_LearnPreviousActionPerformed
        if (learningIndex > 0) {
            learningIndex--;
            java.util.List<Hiragana> all = learningManager.getAll();
            Hiragana prev = all.get(learningIndex);
            lbl_CurrentHiragana.setIcon(
                    new javax.swing.ImageIcon(getClass().getResource(prev.getImageFilePath()))
            );
            lbl_Description.setText(prev.getRomanji());
        } else {
            DialogUtils.showInfo("This is the first Hiragana.");
        }
    }//GEN-LAST:event_btn_LearnPreviousActionPerformed

    private void btn_LearnNextActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_LearnNextActionPerformed
        learningIndex++;
        java.util.List<Hiragana> all = learningManager.getAll();
        if (learningIndex < all.size()) {
            Hiragana next = all.get(learningIndex);
            lbl_CurrentHiragana.setIcon(new javax.swing.ImageIcon(getClass().getResource(next.getImageFilePath())));
            lbl_Description.setText(next.getRomanji());
        } else {
            DialogUtils.showInfo("Lesson Finished", "You’ve finished all Hiragana!");
            showCard(CARD_DASHBOARD);
            learningIndex = 0;
        }
    }//GEN-LAST:event_btn_LearnNextActionPerformed


    private void btn_NextQuesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_NextQuesActionPerformed
        loadNextQuizQuestion();
    }//GEN-LAST:event_btn_NextQuesActionPerformed
    
    private void colorOptionButton(JLabel[] button, String selected, String correct) {
        for (int i = 0; i < button.length; i++) {
            if (button[i].getAccessibleContext().getAccessibleName().equals(selected)) {
                if (button[i].getAccessibleContext().getAccessibleName().equals(correct))
                    button[i].setBackground(GREEN);
                else
                    button[i].setBackground(RED);
            } else {
                if (button[i].getAccessibleContext().getAccessibleName().equals(correct))
                    button[i].setBackground(GREEN);
                else
                    button[i].setBackground(Color.WHITE);
            }         
        }
        for (int i = 0; i < button.length; i++) {
            button[i].setVisible(true);
        }
    }
    
    private String getSelectedOption() {
        if (btn_OptionA.isSelected())
            return "A"; 
               
        if (btn_OptionB.isSelected())
            return "B";
            
        if (btn_OptionC.isSelected())
            return "C";
        
        if (btn_OptionD.isSelected())
            return "D";
        return null;
    }
    
    private void btn_OptionAActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_OptionAActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btn_OptionAActionPerformed

    private void btn_OptionBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_OptionBActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btn_OptionBActionPerformed

    private void btn_OptionCActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_OptionCActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btn_OptionCActionPerformed

    private void btn_OptionDActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_OptionDActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btn_OptionDActionPerformed

    private void btn_SubmitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_SubmitActionPerformed
        HiraganaQuestion current = quizManager.getCurrentQuestion();
        if(current.isMultipleChoice()) {
            String selected = getSelectedOption(); // returns "A", "B", etc.
            if (selected == null) {
                DialogUtils.showInfo("Please select an option.");
                return;
            }
            
            Hiragana[] options = current.getOptions();
            JToggleButton[] buttons = {btn_OptionA, btn_OptionB, btn_OptionC, btn_OptionD};
            JLabel[] labels = {lbl_OptionA, lbl_OptionB, lbl_OptionC, lbl_OptionD};
                
            for (int i = 0; i < buttons.length; i++) {
                labels[i].setIcon( new ImageIcon(new ImageIcon(
                        getClass().getResource(options[i].getImageFileTransBackPath())).
                        getImage().getScaledInstance(140, 140, Image.SCALE_SMOOTH) ));
                buttons[i].setVisible(false);
            }
            
            String correct = quizManager.checkAnswer(selected); // returns "A", "B", etc.
            colorOptionButton(labels, selected, correct);
            
            btn_Submit.setVisible(false);
            btn_Submit.setEnabled(false);
            btn_NextQues.setVisible(true);
            btn_NextQues.setEnabled(true);
        } else {
            try {
                Validator.validateInput(txf_QuizAnswer.getText());
                String userAnswer = txf_QuizAnswer.getText().trim();
                String correct = quizManager.checkAnswer(userAnswer);
                
                if (correct.equals("correct")) {
                    javax.swing.border.Border outline = BorderFactory.createLineBorder(new Color(153,255,153), 3);
                    javax.swing.border.Border padding = BorderFactory.createEmptyBorder(1, 70, 1, 1);
                    javax.swing.border.Border compound = BorderFactory.createCompoundBorder(outline, padding);
                    
                    lbl_QuizAnswerFeedback.setText("<html>Your answer:&nbsp;&nbsp;<b>" + userAnswer + "</b></html>");

                    lbl_QuizAnswerFeedback.setBounds(491, 570 , 320 , 60);
                    lbl_QuizAnswerFeedback.setBorder(compound);
                    lbl_tickOrCross.setIcon(new ImageIcon(getClass().getResource(TICK_IMAGE)));
                    lbl_tickOrCross.setBounds(495, 570, 60, 60);
                } else {
                    javax.swing.border.Border outline = BorderFactory.createLineBorder(new Color(255,102,102), 3);
                    javax.swing.border.Border padding = BorderFactory.createEmptyBorder(1, 60, 1, 1);
                    javax.swing.border.Border compound = BorderFactory.createCompoundBorder(outline, padding);
                    lbl_QuizAnswerFeedback.setText("<html>Your answer:&nbsp;&nbsp;" + userAnswer + "&nbsp;&nbsp;|" 
                            + "&nbsp;&nbsp;<b>Correct:&nbsp;&nbsp;" + correct + "</b> </html>");
                    lbl_QuizAnswerFeedback.setBounds(421, 570, 470, 60);
                    lbl_QuizAnswerFeedback.setBorder(compound);
                    lbl_tickOrCross.setIcon(new ImageIcon(getClass().getResource(CROSS_IMAGE)));
                    lbl_tickOrCross.setBounds(420, 570, 60, 60);
                }
                
                btn_Submit.setEnabled(false);
                btn_Submit.setVisible(false);
                txf_QuizAnswer.setVisible(false);
                txf_QuizAnswer.setText("");
                
                btn_NextQues.setEnabled(true);
                btn_NextQues.setVisible(true);
                lbl_QuizAnswerFeedback.setVisible(true);
                lbl_tickOrCross.setVisible(true);
                
            } catch(ValidationException v) {
                DialogUtils.showError(v);
            }
        }
        
    }//GEN-LAST:event_btn_SubmitActionPerformed

    private void txf_QuizAnswerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txf_QuizAnswerActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txf_QuizAnswerActionPerformed

    private void btn_PlayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_PlayActionPerformed
        playCurrentHiraganaSound();
    }//GEN-LAST:event_btn_PlayActionPerformed

    private void btn_ScoreboardActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ScoreboardActionPerformed
        showCard(CARD_SCOREBOARD);
        loadScoreboard();
    }//GEN-LAST:event_btn_ScoreboardActionPerformed

    private void btn_HelpActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_HelpActionPerformed
        DialogUtils.showHelp();
    }//GEN-LAST:event_btn_HelpActionPerformed
    
    private void loadScoreboard() {
        // Gets the sorted scoreboard results through UserManager.
        ResultSet resultSet = userManager.getScoreboardData();

        // Stops if the database query failed.
        if (resultSet == null) {
            return;
        }

        // Converts the ResultSet into a temporary table model.
        TableModel queryModel =
                DbUtils.resultSetToTableModel(resultSet);

        // Creates the final model, including the Position column.
        DefaultTableModel scoreboardModel = new DefaultTableModel(
                new Object[]{
                    "Position",
                    "Name",
                    "Surname",
                    "Correct Answers",
                    "Accuracy"
                },
                0
        );

        // Copies each database row into the scoreboard model.
        for (int i = 0; i < queryModel.getRowCount(); i++) {
            scoreboardModel.addRow(new Object[]{
                i + 1,                         // Position: 1, 2, 3...
                queryModel.getValueAt(i, 0),   // Name
                queryModel.getValueAt(i, 1),   // Surname
                queryModel.getValueAt(i, 2),   // Correct Answers
                queryModel.getValueAt(i, 3) + "%"    // Accuracy
            });
        }

        // Places the completed model into the JTable.
        tblScoreboard.setModel(scoreboardModel);
    }
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(KanaDojoUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(KanaDojoUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(KanaDojoUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(KanaDojoUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new KanaDojoUI().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup btnGroup;
    private javax.swing.JButton btn_Back1;
    private javax.swing.JButton btn_Back2;
    private javax.swing.JButton btn_Back3;
    private javax.swing.JButton btn_Help;
    private javax.swing.JButton btn_Learn;
    private javax.swing.JButton btn_LearnNext;
    private javax.swing.JButton btn_LearnPrevious;
    private javax.swing.JButton btn_Login1;
    private javax.swing.JButton btn_Login2;
    private javax.swing.JButton btn_NextQues;
    private javax.swing.JToggleButton btn_OptionA;
    private javax.swing.JToggleButton btn_OptionB;
    private javax.swing.JToggleButton btn_OptionC;
    private javax.swing.JToggleButton btn_OptionD;
    private javax.swing.JButton btn_Play;
    private javax.swing.JButton btn_Quiz;
    private javax.swing.JButton btn_Scoreboard;
    private javax.swing.JButton btn_SignOut;
    private javax.swing.JButton btn_SignUp1;
    private javax.swing.JButton btn_SignUp2;
    private javax.swing.JButton btn_Submit;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lbl_Account1;
    private javax.swing.JLabel lbl_Account2;
    private javax.swing.JLabel lbl_Background1;
    private javax.swing.JLabel lbl_Background2;
    private javax.swing.JLabel lbl_CurrentHiragana;
    private javax.swing.JLabel lbl_Dashboard;
    private javax.swing.JLabel lbl_Description;
    private javax.swing.JLabel lbl_LearnBackground;
    private javax.swing.JLabel lbl_Login1;
    private javax.swing.JLabel lbl_Login2;
    private javax.swing.JLabel lbl_Name1;
    private javax.swing.JLabel lbl_Name2;
    private javax.swing.JLabel lbl_OptionA;
    private javax.swing.JLabel lbl_OptionB;
    private javax.swing.JLabel lbl_OptionC;
    private javax.swing.JLabel lbl_OptionD;
    private javax.swing.JLabel lbl_Password1;
    private javax.swing.JLabel lbl_Password2;
    private javax.swing.JLabel lbl_QuizAnswerFeedback;
    private javax.swing.JLabel lbl_QuizBackground;
    private javax.swing.JLabel lbl_QuizQuestion;
    private javax.swing.JLabel lbl_QuizQuestionHiragana;
    private javax.swing.JLabel lbl_Scoreboard;
    private javax.swing.JLabel lbl_SignOut;
    private javax.swing.JLabel lbl_Surname1;
    private javax.swing.JLabel lbl_Surname2;
    private javax.swing.JLabel lbl_Username;
    private javax.swing.JLabel lbl_WelcomeKanaDojoLogin;
    private javax.swing.JLabel lbl_WelcomeKanaDojoSignUp;
    private javax.swing.JLabel lbl_quizCount;
    private javax.swing.JLabel lbl_text1;
    private javax.swing.JLabel lbl_text2;
    private javax.swing.JLabel lbl_tickOrCross;
    private javax.swing.JPanel pnlContainer1;
    private javax.swing.JPanel pnlContainer2;
    private javax.swing.JPanel pnlDashboard;
    private javax.swing.JPanel pnlLearning;
    private javax.swing.JPanel pnlLogin;
    private javax.swing.JPanel pnlQuiz;
    private javax.swing.JPanel pnlScoreboard;
    private javax.swing.JPanel pnlSignOut;
    private javax.swing.JPanel pnlSignUp;
    private javax.swing.JPasswordField pwf_Login;
    private javax.swing.JPasswordField pwf_SignUp;
    private javax.swing.JTable tblScoreboard;
    private javax.swing.JTextField txf_Name1;
    private javax.swing.JTextField txf_Name2;
    private javax.swing.JTextField txf_QuizAnswer;
    private javax.swing.JTextField txf_Surname1;
    private javax.swing.JTextField txf_Surname2;
    // End of variables declaration//GEN-END:variables
}
