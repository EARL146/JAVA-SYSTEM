package com.streetfood;
import com.streetfood.ui.AppFrame; import javax.swing.*;
public class Main { public static void main(String[] args){ SwingUtilities.invokeLater(()->{try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}catch(Exception ignored){} new AppFrame().setVisible(true);}); } }
