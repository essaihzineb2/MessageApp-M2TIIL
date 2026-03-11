package main.java.com.ubo.tp.message.ihm.components;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import main.java.com.ubo.tp.message.datamodel.Channel;

public class ChannelPanel extends JPanel {
    private Channel channel;
    private JLabel iconLabel;
    private JLabel nameLabel;
    private JLabel notificationLabel;
    
    public ChannelPanel(Channel channel) {
        this.channel = channel;
        this.setLayout(new BorderLayout(5, 0));
        this.setBorder(new EmptyBorder(5, 10, 5, 10));
        this.setBackground(Color.WHITE);
        createComponents();
    }
    
    private void createComponents() {
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        leftPanel.setOpaque(false);
        
        iconLabel = new JLabel();
        if (channel.isPublic()) {
            iconLabel.setText("#");
            iconLabel.setForeground(new Color(100, 100, 100));
        } else {
            iconLabel.setText("🔒");
        }
        iconLabel.setFont(iconLabel.getFont().deriveFont(Font.BOLD, 14f));
        
        nameLabel = new JLabel(channel.getName());
        nameLabel.setFont(nameLabel.getFont().deriveFont(Font.PLAIN, 13f));
        
        leftPanel.add(iconLabel);
        leftPanel.add(nameLabel);
        
        notificationLabel = new JLabel();
        notificationLabel.setVisible(false);
        
        this.add(leftPanel, BorderLayout.CENTER);
        this.add(notificationLabel, BorderLayout.EAST);
    }
    
    public void setHasNewMessage(boolean hasNew) {
        if (hasNew) {
            notificationLabel.setText("🔴");
            notificationLabel.setVisible(true);
        } else {
            notificationLabel.setVisible(false);
        }
    }
    
    public void setSelected(boolean selected) {
        if (selected) {
            this.setBackground(new Color(220, 230, 255));
            nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD));
        } else {
            this.setBackground(Color.WHITE);
            nameLabel.setFont(nameLabel.getFont().deriveFont(Font.PLAIN));
        }
    }
    
    public Channel getChannel() {
        return channel;
    }
}