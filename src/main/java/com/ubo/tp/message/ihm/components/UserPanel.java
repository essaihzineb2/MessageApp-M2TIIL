package main.java.com.ubo.tp.message.ihm.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import main.java.com.ubo.tp.message.datamodel.User;

/**
 * Composant graphique pour afficher un utilisateur.
 * 
 * Affiche :
 * - Indicateur de présence (en ligne / hors ligne)
 * - Nom de l'utilisateur
 * - Tag (@login)
 * 
 * Implémente SRS-MAP-CHN-010 : Indicateur de présence en ligne
 * 
 * @author Zineb
 */
public class UserPanel extends JPanel {
    
    private User user;
    private JLabel statusIcon;
    private JLabel nameLabel;
    private JLabel tagLabel;
    
    /**
     * Constructeur
     * 
     * @param user L'utilisateur à afficher
     */
    public UserPanel(User user) {
        this.user = user;
        
        // Configuration du panel
        this.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 2));
        this.setBorder(new EmptyBorder(3, 5, 3, 5));
        this.setBackground(Color.WHITE);
        
        // Créer les composants
        createComponents();
    }
    
    /**
     * Crée les composants visuels
     */
    private void createComponents() {
        // Indicateur de présence (SRS-MAP-CHN-010)
        statusIcon = new JLabel();
        updateStatusIcon();
        
        // Nom de l'utilisateur
        nameLabel = new JLabel(user.getName());
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.PLAIN, 12f));
        
        // Tag (@login) en gris et petit
        tagLabel = new JLabel("@" + user.getUserTag());
        tagLabel.setFont(tagLabel.getFont().deriveFont(Font.PLAIN, 10f));
        tagLabel.setForeground(Color.GRAY);
        
        // Ajouter au panel
        this.add(statusIcon);
        this.add(nameLabel);
        this.add(tagLabel);
    }
    
    /**
     * Met à jour l'icône de statut selon l'état de l'utilisateur
     */
    private void updateStatusIcon() {
        if (user.isOnline()) {
            // 🟢 Vert = en ligne
            statusIcon.setText("🟢");
            statusIcon.setToolTipText("En ligne");
        } else {
            // ⚪ Gris = hors ligne
            statusIcon.setText("⚪");
            statusIcon.setToolTipText("Hors ligne");
        }
    }
    
    /**
     * Rafraîchit l'affichage (si le statut a changé)
     */
    public void refresh() {
        updateStatusIcon();
        this.revalidate();
        this.repaint();
    }
    
    /**
     * Retourne l'utilisateur affiché
     * 
     * @return L'utilisateur
     */
    public User getUser() {
        return user;
    }
}