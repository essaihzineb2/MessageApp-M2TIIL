package main.java.com.ubo.tp.message.ihm.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import main.java.com.ubo.tp.message.core.DataManager;
import main.java.com.ubo.tp.message.core.database.IDatabaseObserver;
import main.java.com.ubo.tp.message.core.session.Session;
import main.java.com.ubo.tp.message.datamodel.Channel;
import main.java.com.ubo.tp.message.datamodel.Message;
import main.java.com.ubo.tp.message.datamodel.User;

/**
 * Panel affichant la liste des messages avec VÉRIFICATION DES PERMISSIONS
 * et SUPPRESSION DE MESSAGES (MSG-006).
 * 
 * VERSION COMPLÈTE AVEC TOUTES LES MODIFICATIONS
 * 
 * @author Zineb
 */
public class MessageListPanel extends JPanel implements IDatabaseObserver {
    
    private DataManager mDataManager;
    private Session mSession;
    private Channel mCurrentChannel;
    
    private JTextField searchField;
    private JPanel messagesContainer;
    private JScrollPane scrollPane;
    
    private List<Message> allChannelMessages;
    
    public MessageListPanel(DataManager dataManager, Session session) {
        this.mDataManager = dataManager;
        this.mSession = session;
        this.allChannelMessages = new ArrayList<>();
        
        this.setLayout(new BorderLayout());
        this.setBorder(new EmptyBorder(5, 5, 5, 5));
        this.setBackground(Color.WHITE);
        
        createComponents();
        setupListeners();
        
        mDataManager.addObserver(this);
    }
    
    private void createComponents() {
        // Panel recherche
        JPanel topPanel = new JPanel(new BorderLayout(5, 0));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(new EmptyBorder(0, 0, 10, 0));
        
        searchField = new JTextField();
        searchField.setToolTipText("Rechercher dans les messages...");
        searchField.setEnabled(false);
        
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.add(new JLabel("🔍"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        
        topPanel.add(searchPanel, BorderLayout.CENTER);
        
        // Container messages
        messagesContainer = new JPanel();
        messagesContainer.setLayout(new BoxLayout(messagesContainer, BoxLayout.Y_AXIS));
        messagesContainer.setBackground(Color.WHITE);
        
        scrollPane = new JScrollPane(messagesContainer);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        
        this.add(topPanel, BorderLayout.NORTH);
        this.add(scrollPane, BorderLayout.CENTER);
        
        showPlaceholder("Sélectionnez un canal pour voir les messages");
    }
    
    private void setupListeners() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterMessages(); }
            public void removeUpdate(DocumentEvent e) { filterMessages(); }
            public void changedUpdate(DocumentEvent e) { filterMessages(); }
        });
    }
    
    private void showPlaceholder(String text) {
        messagesContainer.removeAll();
        
        JLabel placeholder = new JLabel(text);
        placeholder.setForeground(Color.GRAY);
        placeholder.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        messagesContainer.add(Box.createVerticalGlue());
        messagesContainer.add(placeholder);
        messagesContainer.add(Box.createVerticalGlue());
        
        messagesContainer.revalidate();
        messagesContainer.repaint();
    }
    
    public void setChannel(Channel channel) {
        this.mCurrentChannel = channel;
        searchField.setEnabled(channel != null);
        searchField.setText("");
        
        refreshMessages();
    }
    
    private void refreshMessages() {
        allChannelMessages.clear();
        
        if (mCurrentChannel == null) {
            searchField.setEnabled(false);
            showPlaceholder("Sélectionnez un canal pour voir les messages");
            return;
        }
        
        // 🔒 SÉCURITÉ : Vérifier que l'utilisateur est membre du canal
        if (!mDataManager.isMemberOf(mSession.getConnectedUser(), mCurrentChannel)) {
            searchField.setEnabled(false);
            showPlaceholder("Vous n'êtes pas membre de ce canal");
            System.err.println("⚠ Tentative d'accès non autorisé au canal : " + mCurrentChannel.getName());
            return;
        }
        
        // Charger les messages
        for (Message message : mDataManager.getMessages()) {
            if (message.getRecipient().equals(mCurrentChannel.getUuid())) {
                allChannelMessages.add(message);
            }
        }
        
        if (allChannelMessages.isEmpty()) {
            showPlaceholder("Aucun message dans " + 
                (mCurrentChannel.getName().startsWith("@") ? "" : "#") + 
                mCurrentChannel.getName());
            return;
        }
        
        allChannelMessages.sort(Comparator.comparingLong(Message::getEmissionDate));
        searchField.setEnabled(true);
        
        filterMessages();
    }
    
    private void filterMessages() {
        String searchText = searchField.getText().trim().toLowerCase();
        
        messagesContainer.removeAll();
        
        if (mCurrentChannel == null || allChannelMessages.isEmpty()) {
            messagesContainer.revalidate();
            messagesContainer.repaint();
            return;
        }
        
        int displayedCount = 0;
        
        for (Message message : allChannelMessages) {
            boolean matches = false;
            
            if (searchText.isEmpty()) {
                matches = true;
            } else {
                String content = message.getText().toLowerCase();
                String authorName = message.getSender().getName().toLowerCase();
                String authorTag = message.getSender().getUserTag().toLowerCase();
                
                matches = content.contains(searchText) || 
                         authorName.contains(searchText) ||
                         authorTag.contains(searchText);
            }
            
            if (matches) {
                boolean isOwnMessage = false;
                if (mSession.getConnectedUser() != null) {
                    isOwnMessage = message.getSender().equals(mSession.getConnectedUser());
                }
                
                MessagePanel messagePanel = new MessagePanel(message, isOwnMessage);
                messagePanel.setMaximumSize(new Dimension(
                    Integer.MAX_VALUE, 
                    messagePanel.getPreferredSize().height
                ));
                
                // ✅ NOUVEAU : Ajouter listener clic droit pour supprimer le message (MSG-006)
                final Message currentMessage = message;
                messagePanel.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (e.isPopupTrigger() || e.getButton() == MouseEvent.BUTTON3) {
                            showMessageContextMenu(currentMessage, messagePanel, e.getX(), e.getY());
                        }
                    }
                    
                    @Override
                    public void mouseReleased(MouseEvent e) {
                        if (e.isPopupTrigger() || e.getButton() == MouseEvent.BUTTON3) {
                            showMessageContextMenu(currentMessage, messagePanel, e.getX(), e.getY());
                        }
                    }
                });
                
                messagesContainer.add(messagePanel);
                displayedCount++;
            }
        }
        
        if (displayedCount == 0 && !searchText.isEmpty()) {
            JLabel noResults = new JLabel("Aucun message trouvé pour \"" + searchText + "\"");
            noResults.setForeground(Color.GRAY);
            noResults.setAlignmentX(Component.CENTER_ALIGNMENT);
            
            messagesContainer.add(Box.createVerticalGlue());
            messagesContainer.add(noResults);
            messagesContainer.add(Box.createVerticalGlue());
        }
        
        messagesContainer.revalidate();
        messagesContainer.repaint();
        
        if (searchText.isEmpty()) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    scrollToBottom();
                }
            });
        }
    }
    
    private void scrollToBottom() {
        JScrollBar vertical = scrollPane.getVerticalScrollBar();
        vertical.setValue(vertical.getMaximum());
    }
    
    // ========== MSG-006 : SUPPRESSION DE MESSAGES ==========
    
    /**
     * ✅ Afficher le menu contextuel pour supprimer un message (MSG-006)
     */
    private void showMessageContextMenu(Message message, Component source, int x, int y) {
        User currentUser = mSession.getConnectedUser();
        
        // Vérifier si c'est l'auteur du message
        if (!message.getSender().equals(currentUser)) {
            return; // Pas de menu si pas l'auteur
        }
        
        System.out.println("=== MENU MESSAGE ===");
        System.out.println("Message : " + message.getText());
        System.out.println("Auteur : " + message.getSender().getName());
        
        JPopupMenu menu = new JPopupMenu();
        
        // Option : Supprimer le message
        JMenuItem deleteItem = new JMenuItem("Supprimer ce message");
        deleteItem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                handleDeleteMessage(message);
            }
        });
        menu.add(deleteItem);
        
        // Afficher le menu
        menu.show(source, x, y);
        
        System.out.println("✓ Menu affiché !");
    }
    
    /**
     * ✅ Supprimer un message (MSG-006)
     */
    private void handleDeleteMessage(Message message) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Voulez-vous vraiment supprimer ce message ?\n\n" +
            "\"" + message.getText() + "\"",
            "Supprimer le message",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = mDataManager.deleteMessage(message);
            
            if (success) {
                System.out.println("✓ Message supprimé : " + message.getText());
                refreshMessages();
                
                JOptionPane.showMessageDialog(
                    this,
                    "Le message a été supprimé.",
                    "Message supprimé",
                    JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Impossible de supprimer le message.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }
    
    // ========== OBSERVER METHODS ==========
    
    public void notifyMessageAdded(Message addedMessage) {
        if (mCurrentChannel != null 
            && addedMessage.getRecipient().equals(mCurrentChannel.getUuid())) {
            refreshMessages();
        }
    }
    
    public void notifyMessageDeleted(Message deletedMessage) {
        if (mCurrentChannel != null 
            && deletedMessage.getRecipient().equals(mCurrentChannel.getUuid())) {
            refreshMessages();
        }
    }
    
    public void notifyMessageModified(Message modifiedMessage) {
        if (mCurrentChannel != null 
            && modifiedMessage.getRecipient().equals(mCurrentChannel.getUuid())) {
            refreshMessages();
        }
    }
    
    public void notifyUserAdded(User addedUser) {}
    public void notifyUserDeleted(User deletedUser) {}
    public void notifyUserModified(User modifiedUser) { refreshMessages(); }
    public void notifyChannelAdded(Channel addedChannel) {}
    
    public void notifyChannelDeleted(Channel deletedChannel) {
        if (mCurrentChannel != null 
            && deletedChannel.getUuid().equals(mCurrentChannel.getUuid())) {
            mCurrentChannel = null;
            searchField.setEnabled(false);
            showPlaceholder("Ce canal a été supprimé");
        }
    }
    
    public void notifyChannelModified(Channel modifiedChannel) {}
    /**
     * Rafraîchir l'affichage des messages (alias pour refreshMessages)
     */
    public void refresh() {
        refreshMessages();
    }


}