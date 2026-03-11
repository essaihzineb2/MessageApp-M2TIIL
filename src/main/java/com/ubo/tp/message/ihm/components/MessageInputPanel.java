package main.java.com.ubo.tp.message.ihm.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import main.java.com.ubo.tp.message.core.DataManager;
import main.java.com.ubo.tp.message.core.session.Session;
import main.java.com.ubo.tp.message.datamodel.Channel;
import main.java.com.ubo.tp.message.datamodel.Message;

/**
 * Composant de saisie de message avec VÉRIFICATION DES PERMISSIONS.
 * 
 * VERSION SÉCURISÉE - Bloque l'envoi si l'utilisateur n'est pas membre
 * 
 * @author Zineb
 */
public class MessageInputPanel extends JPanel {
	
	/**
	 * Interface de callback pour notifier l'envoi d'un message
	 */
	public interface MessageSentListener {
	    void onMessageSent();
	}
    
    private static final int MAX_CHARACTERS = 200;
    
    private DataManager mDataManager;
    private Session mSession;
    private Channel mCurrentChannel;
    
    private JTextField messageField;
    private JButton sendButton;
    private JLabel charCountLabel;
    private MessageSentListener messageSentListener;
    
    public MessageInputPanel(DataManager dataManager, Session session) {
        this.mDataManager = dataManager;
        this.mSession = session;
        
        this.setLayout(new BorderLayout(10, 5));
        this.setBorder(new EmptyBorder(10, 10, 10, 10));
        this.setBackground(Color.WHITE);
        
        createComponents();
        setupListeners();
    }
    
    private void createComponents() {
        messageField = new JTextField();
        messageField.setFont(messageField.getFont().deriveFont(13f));
        
        sendButton = new JButton("Envoyer");
        sendButton.setEnabled(false);
        
        charCountLabel = new JLabel("0/" + MAX_CHARACTERS);
        charCountLabel.setFont(charCountLabel.getFont().deriveFont(10f));
        charCountLabel.setForeground(Color.GRAY);
        
        JPanel rightPanel = new JPanel(new BorderLayout(5, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(charCountLabel, BorderLayout.NORTH);
        rightPanel.add(sendButton, BorderLayout.CENTER);
        
        this.add(messageField, BorderLayout.CENTER);
        this.add(rightPanel, BorderLayout.EAST);
    }
    
    private void setupListeners() {
        sendButton.addActionListener(e -> sendMessage());
        
        messageField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sendMessage();
                }
            }
            
            @Override
            public void keyReleased(KeyEvent e) {
                updateCharCount();
            }
        });
    }
    
    private void sendMessage() {
        String content = messageField.getText().trim();
        
        if (content.isEmpty() || mCurrentChannel == null) {
            return;
        }
        
        if (content.length() > MAX_CHARACTERS) {
            JOptionPane.showMessageDialog(
                this,
                "Le message ne peut pas dépasser " + MAX_CHARACTERS + " caractères.",
                "Message trop long",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        
        // 🔒 SÉCURITÉ : Vérifier que l'utilisateur peut envoyer des messages
        if (!mDataManager.canSendMessage(mSession.getConnectedUser(), mCurrentChannel)) {
            JOptionPane.showMessageDialog(
                this,
                "Vous n'êtes pas autorisé à envoyer des messages dans ce canal.\n" +
                "Seuls les membres peuvent envoyer des messages.",
                "Action non autorisée",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }
        
        // Créer et envoyer le message
        Message message = new Message(
            mSession.getConnectedUser(),
            mCurrentChannel.getUuid(),
            content
        );
        
        mDataManager.sendMessage(message);
     // ✅ Notifier que le message a été envoyé
        if (messageSentListener != null) {
            messageSentListener.onMessageSent();
        }
        messageField.setText("");
        updateCharCount();
        
        String channelName = mCurrentChannel.getName().startsWith("@") ? 
            mCurrentChannel.getName() : "#" + mCurrentChannel.getName();
        System.out.println("✓ Message envoyé dans " + channelName);
    }
    
    private void updateCharCount() {
        int length = messageField.getText().length();
        charCountLabel.setText(length + "/" + MAX_CHARACTERS);
        
        if (length > MAX_CHARACTERS) {
            charCountLabel.setForeground(Color.RED);
        } else if (length > MAX_CHARACTERS * 0.8) {
            charCountLabel.setForeground(Color.ORANGE);
        } else {
            charCountLabel.setForeground(Color.GRAY);
        }
    }
    
    public void setCurrentChannel(Channel channel) {
        this.mCurrentChannel = channel;
        
        // Activer/désactiver selon le canal et les permissions
        boolean canSend = false;
        
        if (channel != null && mSession.getConnectedUser() != null) {
            //SÉCURITÉ : Vérifier que l'utilisateur est membre
            canSend = mDataManager.isMemberOf(mSession.getConnectedUser(), channel);
        }
        
        sendButton.setEnabled(canSend);
        messageField.setEnabled(canSend);
        
        if (canSend) {
            messageField.requestFocus();
        } else if (channel != null) {
            // Canal sélectionné mais pas membre
            messageField.setToolTipText("Vous devez être membre de ce canal pour envoyer des messages");
        }
    }
    /**
     * Définir le listener d'envoi de message
     */
    public void setMessageSentListener(MessageSentListener listener) {
        this.messageSentListener = listener;
    }

}