package main.java.com.ubo.tp.message.ihm.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import main.java.com.ubo.tp.message.core.DataManager;
import main.java.com.ubo.tp.message.core.database.IDatabaseObserver;
import main.java.com.ubo.tp.message.core.session.Session;
import main.java.com.ubo.tp.message.datamodel.Channel;
import main.java.com.ubo.tp.message.datamodel.Message;
import main.java.com.ubo.tp.message.datamodel.User;

/**
 * Panneau de notifications affichant :
 * - Messages non lus (SRS-MAP-CHN-009)
 * - Mentions (SRS-MAP-MSG-009)
 * - Notifications push (SRS-MAP-MSG-010)
 * 
 * @author Zineb
 */
public class NotificationPanel extends JPanel implements IDatabaseObserver {
    
    private DataManager mDataManager;
    private Session mSession;
    
    private JLabel unreadCountLabel;
    private JLabel mentionsCountLabel;
    private JPanel notificationContainer;
    
    private NotificationClickListener notificationClickListener;
    
    public NotificationPanel(DataManager dataManager, Session session) {
        this.mDataManager = dataManager;
        this.mSession = session;
        
        this.setLayout(new BorderLayout(5, 5));
        this.setBackground(new Color(255, 251, 230)); // Jaune pâle
        this.setBorder(new EmptyBorder(5, 10, 5, 10));
        this.setVisible(false); // Masqué par défaut
        
        createComponents();
        mDataManager.addObserver(this);
    }
    
    private void createComponents() {
        // Panel gauche : Indicateurs
        JPanel indicatorsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        indicatorsPanel.setOpaque(false);
        
        // Badge messages non lus
        unreadCountLabel = new JLabel();
        unreadCountLabel.setFont(unreadCountLabel.getFont().deriveFont(Font.BOLD, 11f));
        unreadCountLabel.setForeground(Color.WHITE);
        unreadCountLabel.setBackground(new Color(255, 59, 48)); // Rouge
        unreadCountLabel.setOpaque(true);
        unreadCountLabel.setBorder(new EmptyBorder(3, 8, 3, 8));
        unreadCountLabel.setVisible(false);
        unreadCountLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        unreadCountLabel.setToolTipText("Cliquez pour voir les messages non lus");
        
        // Badge mentions
        mentionsCountLabel = new JLabel();
        mentionsCountLabel.setFont(mentionsCountLabel.getFont().deriveFont(Font.BOLD, 11f));
        mentionsCountLabel.setForeground(Color.WHITE);
        mentionsCountLabel.setBackground(new Color(255, 149, 0)); // Orange
        mentionsCountLabel.setOpaque(true);
        mentionsCountLabel.setBorder(new EmptyBorder(3, 8, 3, 8));
        mentionsCountLabel.setVisible(false);
        mentionsCountLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        mentionsCountLabel.setToolTipText("Cliquez pour voir vos mentions");
        
        indicatorsPanel.add(unreadCountLabel);
        indicatorsPanel.add(mentionsCountLabel);
        
        // Panel droit : Notifications flottantes
        notificationContainer = new JPanel();
        notificationContainer.setLayout(new BoxLayout(notificationContainer, BoxLayout.Y_AXIS));
        notificationContainer.setOpaque(false);
        
        this.add(indicatorsPanel, BorderLayout.WEST);
        this.add(notificationContainer, BorderLayout.CENTER);
        
        setupListeners();
    }
    
    private void setupListeners() {
        unreadCountLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (notificationClickListener != null) {
                    notificationClickListener.onUnreadClicked();
                }
            }
        });
        
        mentionsCountLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (notificationClickListener != null) {
                    notificationClickListener.onMentionsClicked();
                }
            }
        });
    }
    
    /**
     * Rafraîchit les indicateurs de notifications
     */
    public void refresh() {
        User currentUser = mSession.getConnectedUser();
        if (currentUser == null) {
            this.setVisible(false);
            return;
        }
        
        // Compter les messages non lus
        int unreadCount = mDataManager.getTotalUnreadCount(currentUser);
        
        // Compter les mentions
        int mentionsCount = mDataManager.getUnreadMentionsCount(currentUser);
        
        // Mettre à jour l'affichage
        if (unreadCount > 0) {
            unreadCountLabel.setText(unreadCount + " message" + (unreadCount > 1 ? "s" : "") + " non lu" + (unreadCount > 1 ? "s" : ""));
            unreadCountLabel.setVisible(true);
        } else {
            unreadCountLabel.setVisible(false);
        }
        
        if (mentionsCount > 0) {
            mentionsCountLabel.setText(mentionsCount + " mention" + (mentionsCount > 1 ? "s" : ""));
            mentionsCountLabel.setVisible(true);
        } else {
            mentionsCountLabel.setVisible(false);
        }
        
        // Afficher le panel si notifications
        boolean hasNotifications = unreadCount > 0 || mentionsCount > 0;
        this.setVisible(hasNotifications);
    }
    
    /**
     * Affiche une notification toast pour un nouveau message
     * (SRS-MAP-MSG-010)
     * 
     * @param message Le nouveau message
     * @param channel Le canal source
     */
    public void showMessageNotification(Message message, Channel channel) {
        User currentUser = mSession.getConnectedUser();
        
        // Ne pas notifier ses propres messages
        if (message.getSender().equals(currentUser)) {
            return;
        }
        
        // Créer la notification
        JPanel toast = createToast(message, channel);
        notificationContainer.add(toast);
        notificationContainer.revalidate();
        notificationContainer.repaint();
        
        // Auto-suppression après 5 secondes
        Timer timer = new Timer(5000, e -> {
            notificationContainer.remove(toast);
            notificationContainer.revalidate();
            notificationContainer.repaint();
        });
        timer.setRepeats(false);
        timer.start();
    }
    
    /**
     * Crée un toast de notification
     */
    private JPanel createToast(Message message, Channel channel) {
        JPanel toast = new JPanel(new BorderLayout(5, 5));
        toast.setBackground(Color.WHITE);
        toast.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            new EmptyBorder(5, 10, 5, 10)
        ));
        toast.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        toast.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        // Icône
        String icon = mDataManager.isDirectMessage(channel) ? "💬" : 
                     (channel.isPublic() ? "#" : "🔒");
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(iconLabel.getFont().deriveFont(Font.BOLD, 16f));
        
        // Contenu
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        
        JLabel senderLabel = new JLabel(message.getSender().getName() + " dans " + channel.getName());
        senderLabel.setFont(senderLabel.getFont().deriveFont(Font.BOLD, 11f));
        
        String messageText = message.getText();
        if (messageText.length() > 50) {
            messageText = messageText.substring(0, 47) + "...";
        }
        JLabel messageLabel = new JLabel(messageText);
        messageLabel.setFont(messageLabel.getFont().deriveFont(Font.PLAIN, 10f));
        messageLabel.setForeground(Color.GRAY);
        
        contentPanel.add(senderLabel);
        contentPanel.add(messageLabel);
        
        // Bouton fermer
        JButton closeButton = new JButton("×");
        closeButton.setFont(closeButton.getFont().deriveFont(Font.BOLD, 14f));
        closeButton.setFocusPainted(false);
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        closeButton.addActionListener(e -> {
            notificationContainer.remove(toast);
            notificationContainer.revalidate();
            notificationContainer.repaint();
        });
        
        toast.add(iconLabel, BorderLayout.WEST);
        toast.add(contentPanel, BorderLayout.CENTER);
        toast.add(closeButton, BorderLayout.EAST);
        
        // Clic sur le toast pour ouvrir le canal
        toast.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (notificationClickListener != null) {
                    notificationClickListener.onNotificationClicked(channel);
                }
                notificationContainer.remove(toast);
                notificationContainer.revalidate();
                notificationContainer.repaint();
            }
        });
        
        return toast;
    }
    
    public void setNotificationClickListener(NotificationClickListener listener) {
        this.notificationClickListener = listener;
    }
    
    /**
     * Interface pour les actions sur les notifications
     */
    public interface NotificationClickListener {
        void onUnreadClicked();
        void onMentionsClicked();
        void onNotificationClicked(Channel channel);
    }
    
    // ==================== OBSERVER ====================
    
    @Override
    public void notifyMessageAdded(Message addedMessage) {
        refresh();
        
        // Afficher notification si message dans un canal accessible
        User currentUser = mSession.getConnectedUser();
        if (currentUser != null) {
            for (Channel channel : mDataManager.getAccessibleChannels(currentUser)) {
                if (addedMessage.getRecipient().equals(channel.getUuid())) {
                    // Ne pas notifier si c'est notre propre message
                    if (!addedMessage.getSender().equals(currentUser)) {
                        showMessageNotification(addedMessage, channel);
                    }
                    break;
                }
            }
        }
    }
    
    @Override
    public void notifyMessageDeleted(Message deletedMessage) { refresh(); }
    
    @Override
    public void notifyMessageModified(Message modifiedMessage) { refresh(); }
    
    @Override
    public void notifyChannelAdded(Channel addedChannel) {}
    
    @Override
    public void notifyChannelDeleted(Channel deletedChannel) {}
    
    @Override
    public void notifyChannelModified(Channel modifiedChannel) {}
    
    @Override
    public void notifyUserAdded(User addedUser) {}
    
    @Override
    public void notifyUserDeleted(User deletedUser) {}
    
    @Override
    public void notifyUserModified(User modifiedUser) {}
}