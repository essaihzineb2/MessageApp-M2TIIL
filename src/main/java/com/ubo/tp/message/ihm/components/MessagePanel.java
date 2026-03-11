package main.java.com.ubo.tp.message.ihm.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.SimpleDateFormat;
import main.java.com.ubo.tp.message.datamodel.Message;

/**
 * Composant graphique pour afficher un message.
 * 
 * Affiche :
 * - Le nom de l'auteur
 * - L'heure d'envoi
 * - Le contenu du message
 * 
 * @author Zineb
 */
public class MessagePanel extends JPanel {
    
    private Message message;
    private JLabel authorLabel;
    private JLabel contentLabel;
    private SimpleDateFormat timeFormat;
    
    /**
     * Constructeur
     * 
     * @param message Le message à afficher
     * @param isOwnMessage true si c'est un message de l'utilisateur connecté
     */
    public MessagePanel(Message message, boolean isOwnMessage) {
        this.message = message;
        this.timeFormat = new SimpleDateFormat("HH:mm");
        
        // Configuration du panel
        this.setLayout(new BorderLayout(5, 2));
        this.setBorder(new EmptyBorder(5, 10, 5, 10));
        
        // Couleur de fond différente pour ses propres messages
        if (isOwnMessage) {
            this.setBackground(new Color(230, 240, 255)); // Bleu clair
        } else {
            this.setBackground(Color.WHITE);
        }
        
        // Créer les composants
        createComponents();
    }
    
    /**
     * Crée les composants visuels
     */
    private void createComponents() {
        // Panel pour l'en-tête (auteur + heure)
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        headerPanel.setOpaque(false);
        
        // Nom de l'auteur (en gras)
        String authorName = message.getSender().getName();
        authorLabel = new JLabel(authorName);
        authorLabel.setFont(authorLabel.getFont().deriveFont(Font.BOLD));
        authorLabel.setForeground(new Color(0, 102, 204)); // Bleu foncé
        
        // Heure d'envoi (en petit et gris)
        String timeText = timeFormat.format(message.getEmissionDate());
        JLabel timeLabel = new JLabel("(" + timeText + ")");
        timeLabel.setFont(timeLabel.getFont().deriveFont(Font.PLAIN, 10f));
        timeLabel.setForeground(Color.GRAY);
        
        headerPanel.add(authorLabel);
        headerPanel.add(timeLabel);
        
        // Contenu du message
        contentLabel = new JLabel("<html>" + formatContent(message.getText()) + "</html>");
        contentLabel.setBorder(new EmptyBorder(2, 20, 2, 5));
        
        // Ajouter au panel
        this.add(headerPanel, BorderLayout.NORTH);
        this.add(contentLabel, BorderLayout.CENTER);
    }
    
    /**
     * Formate le contenu du message pour l'affichage HTML
     * 
     * @param content Le contenu brut
     * @return Le contenu formaté
     */
    private String formatContent(String content) {
        // Remplacer les retours à la ligne par des <br>
        String formatted = content.replace("\n", "<br>");
        
        // Gérer les mentions @user (optionnel, pour la suite)
        formatted = formatted.replaceAll("@(\\w+)", "<b>@$1</b>");
        
        return formatted;
    }
    
    /**
     * Retourne le message affiché
     * 
     * @return Le message
     */
    public Message getMessage() {
        return message;
    }
}