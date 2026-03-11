package main.java.com.ubo.tp.message.ihm.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import main.java.com.ubo.tp.message.core.DataManager;
import main.java.com.ubo.tp.message.core.database.IDatabaseObserver;
import main.java.com.ubo.tp.message.core.session.Session;
import main.java.com.ubo.tp.message.datamodel.Channel;
import main.java.com.ubo.tp.message.datamodel.Message;
import main.java.com.ubo.tp.message.datamodel.User;

/**
 * VERSION DÉFINITIVEMENT CORRIGÉE - Clic droit fonctionnel
 * 
 * @author Zineb
 */
public class ChannelListPanel extends JPanel implements IDatabaseObserver {
    
    private DataManager mDataManager;
    private Session mSession;
    
    private JTextField searchField;
    
    private DefaultListModel<Channel> channelListModel;
    private JList<Channel> channelList;
    
    private DefaultListModel<Channel> dmListModel;
    private JList<Channel> dmList;
    
    private JButton createButton;
    
    private ChannelSelectionListener channelSelectionListener;
    
    private List<Channel> allChannels;
    private List<Channel> allDMs;
    
    public ChannelListPanel(DataManager dataManager, Session session) {
        this.mDataManager = dataManager;
        this.mSession = session;
        this.allChannels = new ArrayList<>();
        this.allDMs = new ArrayList<>();
        
        this.setLayout(new BorderLayout(5, 5));
        this.setBorder(new EmptyBorder(10, 10, 10, 10));
        this.setBackground(Color.WHITE);
        this.setPreferredSize(new Dimension(250, 0));
        
        createComponents();
        setupListeners();
        
        mDataManager.addObserver(this);
        refreshChannels();
    }
    
    private void createComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("CANAUX");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 14f));
        titleLabel.setBorder(new EmptyBorder(0, 0, 5, 0));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        searchField = new JTextField();
        searchField.setToolTipText("Rechercher un canal...");
        
        JPanel searchPanel = new JPanel(new BorderLayout(5, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.add(new JLabel("🔍"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.setBorder(new EmptyBorder(0, 0, 10, 0));
        searchPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        searchPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        channelListModel = new DefaultListModel<>();
        channelList = new JList<>(channelListModel);
        channelList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        channelList.setCellRenderer(new ChannelRenderer());
        channelList.setBackground(Color.WHITE);
        
        JScrollPane channelScrollPane = new JScrollPane(channelList);
        channelScrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        channelScrollPane.setPreferredSize(new Dimension(230, 200));
        channelScrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        channelScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel dmTitleLabel = new JLabel("MESSAGES PRIVÉS");
        dmTitleLabel.setFont(dmTitleLabel.getFont().deriveFont(Font.BOLD, 14f));
        dmTitleLabel.setBorder(new EmptyBorder(15, 0, 10, 0));
        dmTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        dmListModel = new DefaultListModel<>();
        dmList = new JList<>(dmListModel);
        dmList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        dmList.setCellRenderer(new ChannelRenderer());
        dmList.setBackground(Color.WHITE);
        
        JScrollPane dmScrollPane = new JScrollPane(dmList);
        dmScrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        dmScrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        createButton = new JButton("+ Créer un canal");
        createButton.setEnabled(true);
        createButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        createButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        
        mainPanel.add(titleLabel);
        mainPanel.add(searchPanel);
        mainPanel.add(channelScrollPane);
        mainPanel.add(dmTitleLabel);
        mainPanel.add(dmScrollPane);
        mainPanel.add(Box.createVerticalGlue());
        
        this.add(mainPanel, BorderLayout.CENTER);
        this.add(createButton, BorderLayout.SOUTH);
    }
    
    private void setupListeners() {
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filterChannels(); }
            public void removeUpdate(DocumentEvent e) { filterChannels(); }
            public void changedUpdate(DocumentEvent e) { filterChannels(); }
        });
        
        channelList.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    Channel selected = channelList.getSelectedValue();
                    if (selected != null) {
                        dmList.clearSelection();
                        notifyChannelSelection(selected);
                    }
                }
            }
        });
        
        dmList.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    Channel selected = dmList.getSelectedValue();
                    if (selected != null) {
                        channelList.clearSelection();
                        notifyChannelSelection(selected);
                    }
                }
            }
        });
        
        createButton.addActionListener(e -> showCreateChannelDialog());
        
        // ✅ CLIC DROIT CORRIGÉ - Récupération directe du model
        channelList.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleRightClick(e, channelList, channelListModel);
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                handleRightClick(e, channelList, channelListModel);
            }
        });
        
        dmList.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleRightClick(e, dmList, dmListModel);
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                handleRightClick(e, dmList, dmListModel);
            }
        });
    }

    /**
     * ✅ GESTION DU CLIC DROIT - Version finale qui marche !
     */
    private void handleRightClick(MouseEvent e, JList<Channel> list, DefaultListModel<Channel> model) {
        // Vérifier si c'est un clic droit
        if (e.isPopupTrigger() || e.getButton() == MouseEvent.BUTTON3) {
            int index = list.locationToIndex(e.getPoint());
            
            System.out.println("=== CLIC DROIT DÉTECTÉ ===");
            System.out.println("Index : " + index);
            
            if (index >= 0 && index < model.getSize()) {
                // ✅ RÉCUPÉRER LE CANAL DIRECTEMENT DU MODEL (pas de getSelectedValue)
                Channel channel = model.getElementAt(index);
                
                System.out.println("Canal récupéré : " + (channel != null ? channel.getName() : "NULL"));
                
                if (channel != null) {
                    // Sélectionner visuellement
                    list.setSelectedIndex(index);
                    
                    // Afficher le menu
                    showContextMenu(channel, e.getX(), e.getY(), list);
                } else {
                    System.err.println("✗ Canal null à l'index " + index);
                }
            } else {
                System.err.println("✗ Index invalide : " + index + " (taille model : " + model.getSize() + ")");
            }
        }
    }









    /**
     * ✨ GESTION DU CLIC SOURIS - Version qui marche vraiment !
     */
    private void handleMouseClick(MouseEvent e, JList<Channel> list) {
        // Méthode 1 : isPopupTrigger (recommandé, multiplateforme)
        if (e.isPopupTrigger()) {
            showMenuAtClick(e, list);
            return;
        }
        
        // Méthode 2 : Bouton 3 en fallback (au cas où isPopupTrigger ne marche pas)
        if (e.getButton() == MouseEvent.BUTTON3) {
            showMenuAtClick(e, list);
            return;
        }
    }
    
    /**
     * Affiche le menu à la position du clic
     */
    private void showMenuAtClick(MouseEvent e, JList<Channel> list) {
        int index = list.locationToIndex(e.getPoint());
        
        if (index >= 0) {
            list.setSelectedIndex(index);
            Channel channel = list.getSelectedValue();
            
            if (channel != null) {
                showContextMenu(channel, e.getX(), e.getY(), list);
            }
        }
    }
    
    private void notifyChannelSelection(Channel channel) {
        if (channelSelectionListener != null) {
            channelSelectionListener.onChannelSelected(channel);
        }
    }
    
    private void showCreateChannelDialog() {
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        CreateChannelDialog dialog = new CreateChannelDialog(parentFrame, mDataManager, mSession);
        dialog.setVisible(true);
        
        if (dialog.isChannelCreated()) {
            refreshChannels();
        }
    }
    
    /**
     * ✨ MENU CONTEXTUEL avec toutes les options
     */
    private void showContextMenu(Channel channel, int x, int y, JComponent source) {
        if (channel == null) {
            System.err.println("✗ showContextMenu : canal null !");
            return;
        }
        
        System.out.println("=== CRÉATION MENU CONTEXTUEL ===");
        System.out.println("Canal : " + channel.getName());
        
        JPopupMenu menu = new JPopupMenu();
        
        boolean isCreator = channel.getCreator().equals(mSession.getConnectedUser());
        boolean isMember = mDataManager.isMemberOf(mSession.getConnectedUser(), channel);
        boolean isPrivate = channel.isPrivate();
        boolean isDM = mDataManager.isDirectMessage(channel);
        
        System.out.println("- Créateur : " + isCreator);
        System.out.println("- Membre : " + isMember);
        System.out.println("- Privé : " + isPrivate);
        System.out.println("- DM : " + isDM);
        
        // Gérer les membres (seulement pour canaux privés non-DM)
        if (isPrivate && !isDM && isCreator) {
            System.out.println("→ Ajout option : Gérer les membres");
            JMenuItem manageMembersItem = new JMenuItem("Gérer les membres...");
            manageMembersItem.addActionListener(e -> showManageMembersDialog(channel));
            menu.add(manageMembersItem);
            menu.addSeparator();
        }
        
        // Quitter le canal (seulement si membre non-créateur)
        if (isPrivate && !isDM && isMember && !isCreator) {
            System.out.println("→ Ajout option : Quitter");
            JMenuItem leaveItem = new JMenuItem("Quitter le canal");
            leaveItem.addActionListener(e -> handleLeaveChannel(channel));
            menu.add(leaveItem);
        }
        
        // Supprimer (seulement si créateur)
        if (isCreator) {
            System.out.println("→ Ajout option : Supprimer");
            JMenuItem deleteItem = new JMenuItem("Supprimer");
            deleteItem.addActionListener(e -> handleDeleteChannel(channel));
            menu.add(deleteItem);
        }
        
        // Si aucune option
        if (menu.getComponentCount() == 0) {
            System.out.println("→ Aucune option disponible");
            JMenuItem noActionItem = new JMenuItem("Aucune action disponible");
            noActionItem.setEnabled(false);
            menu.add(noActionItem);
        }
        
        System.out.println("Nombre d'options : " + menu.getComponentCount());
        System.out.println("Affichage du menu à x=" + x + ", y=" + y);
        
        // AFFICHER LE MENU
        menu.show(source, x, y);
        
        System.out.println("✓ Menu affiché !");
        System.out.println("================================");
    }
    
    private void showManageMembersDialog(Channel channel) {
        Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(this);
        ManageChannelMembersDialog dialog = new ManageChannelMembersDialog(
            parentFrame, mDataManager, mSession, channel
        );
        dialog.setVisible(true);
        
        if (dialog.hasChanges()) {
            refreshChannels();
        }
    }
    
    private void handleLeaveChannel(Channel channel) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Voulez-vous vraiment quitter ce canal ?\n\"" + channel.getName() + "\"",
            "Quitter le canal",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = mDataManager.leaveChannel(channel, mSession.getConnectedUser());
            
            if (success) {
                refreshChannels();
                if (channelSelectionListener != null) {
                    channelSelectionListener.onChannelSelected(null);
                }
            }
        }
    }
    
    private void handleDeleteChannel(Channel channel) {
        if (!channel.getCreator().equals(mSession.getConnectedUser())) {
            JOptionPane.showMessageDialog(this, "Seul le créateur peut supprimer ce canal.", 
                "Action non autorisée", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String type = mDataManager.isDirectMessage(channel) ? "message privé" : 
                     (channel.isPublic() ? "canal public" : "canal privé");
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Supprimer ce " + type + " ?\n\"" + channel.getName() + "\"",
            "Confirmer", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = mDataManager.deleteChannel(channel);
            if (success) {
                refreshChannels();
                if (channelSelectionListener != null) {
                    channelSelectionListener.onChannelSelected(null);
                }
            }
        }
    }
    
    private void refreshChannels() {
        allChannels.clear();
        allDMs.clear();
        
        User currentUser = mSession.getConnectedUser();
        if (currentUser == null) {
            System.out.println("ChannelListPanel : En attente de connexion...");
            filterChannels();
            return;
        }
        
        List<Channel> accessibleChannels = new ArrayList<>(mDataManager.getAccessibleChannels(currentUser));
        accessibleChannels.sort((c1, c2) -> c1.getName().compareToIgnoreCase(c2.getName()));
        
        for (Channel channel : accessibleChannels) {
            if (mDataManager.isDirectMessage(channel)) {
                allDMs.add(channel);
            } else {
                allChannels.add(channel);
            }
        }
        
        filterChannels();
        
        System.out.println("ChannelListPanel : " + allChannels.size() + " canaux, " + allDMs.size() + " DM");
    }
    
    private void filterChannels() {
        String searchText = searchField.getText().trim().toLowerCase();
        
        channelListModel.clear();
        dmListModel.clear();
        
        for (Channel channel : allChannels) {
            if (searchText.isEmpty() || channel.getName().toLowerCase().contains(searchText)) {
                channelListModel.addElement(channel);
            }
        }
        
        for (Channel dm : allDMs) {
            if (searchText.isEmpty() || dm.getName().toLowerCase().contains(searchText)) {
                dmListModel.addElement(dm);
            }
        }
    }
    
    public void refresh() {
        refreshChannels();
    }
    
    public void selectChannel(Channel channel) {
        if (mDataManager.isDirectMessage(channel)) {
            dmList.setSelectedValue(channel, true);
            channelList.clearSelection();
        } else {
            channelList.setSelectedValue(channel, true);
            dmList.clearSelection();
        }
    }
    
    public void setChannelSelectionListener(ChannelSelectionListener listener) {
        this.channelSelectionListener = listener;
    }
    
    // ==================== RENDERER AVEC BADGES ====================
    
    private class ChannelRenderer extends JPanel implements ListCellRenderer<Channel> {
        private JLabel iconLabel;
        private JLabel nameLabel;
        private JLabel badgeLabel;
        
        public ChannelRenderer() {
            this.setLayout(new BorderLayout(5, 5));
            this.setOpaque(true);
            
            JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
            leftPanel.setOpaque(false);
            
            iconLabel = new JLabel();
            iconLabel.setFont(iconLabel.getFont().deriveFont(Font.BOLD, 14f));
            
            nameLabel = new JLabel();
            nameLabel.setFont(nameLabel.getFont().deriveFont(Font.PLAIN, 13f));
            
            leftPanel.add(iconLabel);
            leftPanel.add(nameLabel);
            
            badgeLabel = new JLabel();
            badgeLabel.setFont(badgeLabel.getFont().deriveFont(Font.BOLD, 10f));
            badgeLabel.setForeground(Color.WHITE);
            badgeLabel.setBackground(new Color(255, 59, 48));
            badgeLabel.setOpaque(true);
            badgeLabel.setBorder(new EmptyBorder(2, 6, 2, 6));
            badgeLabel.setVisible(false);
            
            this.add(leftPanel, BorderLayout.WEST);
            this.add(badgeLabel, BorderLayout.EAST);
        }
        
        public Component getListCellRendererComponent(
                JList<? extends Channel> list, Channel channel,
                int index, boolean isSelected, boolean cellHasFocus) {
            
            if (mDataManager.isDirectMessage(channel)) {
                iconLabel.setText("💬");
            } else if (channel.isPublic()) {
                iconLabel.setText("#");
                iconLabel.setForeground(new Color(100, 100, 100));
            } else {
                iconLabel.setText("🔒");
            }
            
            nameLabel.setText(channel.getName());
            
            int unreadCount = mDataManager.getUnreadMessageCount(channel, mSession.getConnectedUser());
            
            if (unreadCount > 0) {
                badgeLabel.setText(String.valueOf(unreadCount));
                badgeLabel.setVisible(true);
            } else {
                badgeLabel.setVisible(false);
            }
            
            if (isSelected) {
                this.setBackground(new Color(220, 230, 255));
                nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD));
            } else {
                this.setBackground(Color.WHITE);
                nameLabel.setFont(nameLabel.getFont().deriveFont(Font.PLAIN));
            }
            
            return this;
        }
    }
    
    public interface ChannelSelectionListener {
        void onChannelSelected(Channel channel);
    }
    
    // Observer
    public void notifyChannelAdded(Channel addedChannel) { refreshChannels(); }
    public void notifyChannelDeleted(Channel deletedChannel) { refreshChannels(); }
    public void notifyChannelModified(Channel modifiedChannel) { refreshChannels(); }
    public void notifyMessageAdded(Message addedMessage) { filterChannels(); }
    public void notifyMessageDeleted(Message deletedMessage) {}
    public void notifyMessageModified(Message modifiedMessage) {}
    public void notifyUserAdded(User addedUser) {}
    public void notifyUserDeleted(User deletedUser) {}
    public void notifyUserModified(User modifiedUser) {}
}