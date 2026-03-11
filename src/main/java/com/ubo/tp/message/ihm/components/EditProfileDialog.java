package main.java.com.ubo.tp.message.ihm.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import main.java.com.ubo.tp.message.core.DataManager;
import main.java.com.ubo.tp.message.core.session.Session;
import main.java.com.ubo.tp.message.datamodel.User;

/**
 * Dialog pour modifier le profil utilisateur (USR-009)
 * 
 * @author Zineb
 */
public class EditProfileDialog extends JDialog {
    
    private DataManager mDataManager;
    private Session mSession;
    
    private JTextField nameField;
    private JLabel tagLabel;
    private JButton saveButton;
    private JButton cancelButton;
    
    private boolean wasModified = false;
    
    public EditProfileDialog(Frame parent, DataManager dataManager, Session session) {
        super(parent, "Modifier mon profil", true);
        
        this.mDataManager = dataManager;
        this.mSession = session;
        
        this.setSize(450, 250);
        this.setLocationRelativeTo(parent);
        this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        
        createComponents();
        setupListeners();
    }
    
    private void createComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        
        // Panel du formulaire
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        User currentUser = mSession.getConnectedUser();
        
        // Tag (non modifiable)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.3;
        formPanel.add(new JLabel("Tag (login) :"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        tagLabel = new JLabel("@" + currentUser.getUserTag());
        tagLabel.setFont(tagLabel.getFont().deriveFont(Font.BOLD));
        tagLabel.setForeground(new Color(100, 100, 100));
        formPanel.add(tagLabel, gbc);
        
        // Nom (modifiable)
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.3;
        formPanel.add(new JLabel("Nom d'utilisateur :"), gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        nameField = new JTextField(currentUser.getName(), 20);
        nameField.setFont(nameField.getFont().deriveFont(14f));
        formPanel.add(nameField, gbc);
        
        // Info
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        JLabel infoLabel = new JLabel("<html><i>Le tag ne peut pas être modifié.<br>Seul le nom d'utilisateur peut être changé.</i></html>");
        infoLabel.setForeground(Color.GRAY);
        formPanel.add(infoLabel, gbc);
        
        // Panel des boutons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        
        cancelButton = new JButton("Annuler");
        saveButton = new JButton("Enregistrer");
        saveButton.setBackground(new Color(70, 130, 180));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        
        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        
        // Assemblage
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        this.add(mainPanel);
    }
    
    private void setupListeners() {
        saveButton.addActionListener(e -> handleSave());
        cancelButton.addActionListener(e -> dispose());
        
        // Enter pour valider
        nameField.addActionListener(e -> handleSave());
    }
    
    private void handleSave() {
        String newName = nameField.getText().trim();
        
        // Validation
        if (newName.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Le nom d'utilisateur ne peut pas être vide.",
                "Nom invalide",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        
        if (newName.length() < 2) {
            JOptionPane.showMessageDialog(
                this,
                "Le nom doit contenir au moins 2 caractères.",
                "Nom trop court",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        
        User currentUser = mSession.getConnectedUser();
        
        // Vérifier si changement
        if (newName.equals(currentUser.getName())) {
            JOptionPane.showMessageDialog(
                this,
                "Aucune modification détectée.",
                "Pas de changement",
                JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }
        
        // Confirmation
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Voulez-vous vraiment changer votre nom en :\n" + newName + " ?",
            "Confirmer la modification",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = mDataManager.updateUserName(currentUser, newName);
            
            if (success) {
                wasModified = true;
                
                JOptionPane.showMessageDialog(
                    this,
                    "Votre nom a été modifié avec succès !",
                    "Modification enregistrée",
                    JOptionPane.INFORMATION_MESSAGE
                );
                
                dispose();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Impossible de modifier le nom.\nVeuillez réessayer.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
    
    public boolean wasModified() {
        return wasModified;
    }
}