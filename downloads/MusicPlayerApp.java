// MusicPlayerApp.java

import javafx.application.Application;
import javafx.beans.value.ChangeListener;
import javafx.collections.MapChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.media.AudioEqualizer;
import javafx.scene.media.EqualizerBand;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class MusicPlayerApp extends Application {
    private MediaPlayer mediaPlayer;
    private ListView<String> playlistView;
    private List<String> playlist = new ArrayList<>();
    private Map<String, String> songPaths = new HashMap<>();
    private Label nowPlaying = new Label("Now Playing: ");
    private ImageView coverArt = new ImageView();
    private Slider volumeSlider = new Slider(0, 1, 0.5);
    private Slider speedSlider = new Slider(0.5, 2.0, 1.0);
    private Slider progressSlider = new Slider();
    private Label currentTimeLabel = new Label("00:00");
    private Label totalTimeLabel = new Label("00:00");
    private boolean isShuffle = false;
    private boolean isRepeat = false;
    private int currentIndex = -1;
    private Map<Integer, Slider> equalizerSliders = new HashMap<>();
    private List<String> fullPlaylist = new ArrayList<>(); // For search restore

    @Override
    public void start(Stage primaryStage) {
        Button openButton = createStyledButton("📂", "Open");
        Button playButton = createStyledButton("▶️", "Play");
        Button pauseButton = createStyledButton("⏸️", "Pause");
        Button nextButton = createStyledButton("⏭️", "Next");
        Button prevButton = createStyledButton("⏮️", "Previous");
        Button shuffleButton = createStyledButton("🔀", "Shuffle");
        Button repeatButton = createStyledButton("🔁", "Repeat");
        Button settingsButton = createStyledButton("⚙️", "Settings");
        Button shareButton = createStyledButton("📤", "Share");
        Button deleteButton = createStyledButton("🗑️", "Delete");
        Button searchButton = createStyledButton("🔍", "Search");
        TextField searchField = new TextField();
        searchField.setPromptText("Search...");

        openButton.setOnAction(e -> openFile(primaryStage));
        playButton.setOnAction(e -> play());
        pauseButton.setOnAction(e -> pause());
        nextButton.setOnAction(e -> next());
        prevButton.setOnAction(e -> previous());
        shuffleButton.setOnAction(e -> isShuffle = !isShuffle);
        repeatButton.setOnAction(e -> isRepeat = !isRepeat);
        settingsButton.setOnAction(e -> openSettings());
        shareButton.setOnAction(e -> openShareDialog());
        deleteButton.setOnAction(e -> deleteSong());
        searchButton.setOnAction(e -> {
            String query = searchField.getText().trim().toLowerCase();
            if (query.isEmpty()) {
                playlistView.getItems().setAll(fullPlaylist);
            } else {
                List<String> filtered = new ArrayList<>();
                for (String song : fullPlaylist) {
                    if (song.toLowerCase().contains(query)) {
                        filtered.add(song);
                    }
                }
                playlistView.getItems().setAll(filtered);
            }
        });

        playlistView = new ListView<>();
        playlistView.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                currentIndex = playlistView.getSelectionModel().getSelectedIndex();
                playSongAtIndex(currentIndex);
            }
        });

        volumeSlider.setShowTickLabels(true);
        volumeSlider.setShowTickMarks(true);
        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (mediaPlayer != null) mediaPlayer.setVolume(newVal.doubleValue());
        });

        speedSlider.setShowTickLabels(true);
        speedSlider.setShowTickMarks(true);
        speedSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (mediaPlayer != null) mediaPlayer.setRate(newVal.doubleValue());
        });

        progressSlider.setMin(0);
        progressSlider.setShowTickLabels(false);
        progressSlider.setShowTickMarks(false);
        progressSlider.setPrefWidth(180);
        progressSlider.setOnMousePressed(e -> seekMedia());
        progressSlider.setOnMouseReleased(e -> seekMedia());

        HBox timeBox = new HBox(10, currentTimeLabel, progressSlider, totalTimeLabel);
        timeBox.setAlignment(Pos.CENTER);

        HBox controls = new HBox(10, prevButton, playButton, pauseButton, nextButton, shuffleButton, repeatButton);
        controls.setAlignment(Pos.CENTER);
        controls.setStyle("-fx-background-color:#1d73c4;");

        VBox leftControls = new VBox(10, openButton, settingsButton, shareButton, deleteButton,
                new Label("Volume"), volumeSlider, new Label("Speed"), speedSlider,
                new Label("Search"), searchField, searchButton);
        leftControls.setAlignment(Pos.TOP_CENTER);
        leftControls.setPadding(new Insets(10));
        leftControls.setBackground(new Background(new BackgroundFill(
                Color.web("#d1ad3f"), CornerRadii.EMPTY, Insets.EMPTY)));

        VBox rightPane = new VBox(playlistView,nowPlaying,coverArt, timeBox );
        rightPane.setAlignment(Pos.TOP_CENTER);
        rightPane.setPadding(new Insets(10));
        rightPane.setStyle("-fx-background-color:#ebdaed;");

        BorderPane root = new BorderPane();
        root.setBottom(controls);
        root.setLeft(leftControls);
        root.setCenter(rightPane);
    
        Image bgImage = new Image("file:background.png");
        BackgroundImage bgi = new BackgroundImage(bgImage,
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true));
        root.setBackground(new Background(
                Arrays.asList(new BackgroundFill(Color.rgb(153, 47, 146, 0.3), CornerRadii.EMPTY, Insets.EMPTY)),
                Arrays.asList(bgi)
        ));

        Scene scene = new Scene(root, 800, 700);
        primaryStage.setScene(scene);
        primaryStage.setTitle("JavaFX Music Player App");
        primaryStage.show();
    }

    private Button createStyledButton(String icon, String tooltipText) {
        Button button = new Button(icon);
        Tooltip tip = new Tooltip(tooltipText);
        button.setTooltip(tip);
        double size = 60;
        button.setMinSize(size, size);
        button.setMaxSize(size, size);
        String baseStyle = String.join("; ",
                "-fx-font-size:16px",
                "-fx-background-color:#84db32",
                "-fx-text-fill:#9744b8",
                "-fx-background-radius:10px",
                "-fx-border-radius:20px");
        button.setStyle(baseStyle);
        button.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
            button.setText(icon + " " + tooltipText);
            button.setStyle(String.join("; ",
                    "-fx-background-color:#4f0d28",
                    "-fx-text-fill:#9744b8",
                    "-fx-font-size:18px",
                    "-fx-background-radius:30px",
                    "-fx-border-radius:30px"));
        });
        button.addEventHandler(MouseEvent.MOUSE_EXITED, e -> {
            button.setText(icon);
            button.setStyle(baseStyle);
        });
        return button;
    }

    private void openFile(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Open Music File");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav", "*.aac"));
        List<File> files = chooser.showOpenMultipleDialog(stage);
        if (files != null) {
            for (File f : files) {
                String name = f.getName();
                playlist.add(name);
                fullPlaylist.add(name);
                songPaths.put(name, f.toURI().toString());
            }
            playlistView.getItems().setAll(playlist);
        }
    }

    private void play() {
        if (mediaPlayer == null && !playlist.isEmpty()) {
            currentIndex = 0;
            playSongAtIndex(currentIndex);
        } else if (mediaPlayer != null) mediaPlayer.play();
    }

    private void pause() {
        if (mediaPlayer != null) mediaPlayer.pause();
    }

    private void next() {
        currentIndex = isShuffle ? new Random().nextInt(playlist.size()) : (currentIndex + 1) % playlist.size();
        playSongAtIndex(currentIndex);
    }

    private void previous() {
        currentIndex = isShuffle ? new Random().nextInt(playlist.size()) : (currentIndex - 1 + playlist.size()) % playlist.size();
        playSongAtIndex(currentIndex);
    }

    private void playSongAtIndex(int index) {
        if (index < 0 || index >= playlistView.getItems().size()) return;
        String name = playlistView.getItems().get(index);
        currentIndex = playlist.indexOf(name);
        String path = songPaths.get(name);
        if (mediaPlayer != null) mediaPlayer.stop();

        Media media = new Media(path);
        media.getMetadata().addListener((MapChangeListener<String, Object>) change -> {
            if ("image".equals(change.getKey()) && change.getValueAdded() instanceof Image) {
                coverArt.setImage((Image) change.getValueAdded());
            }
        });

        mediaPlayer = new MediaPlayer(media);
        mediaPlayer.setVolume(volumeSlider.getValue());
        mediaPlayer.setRate(speedSlider.getValue());

        AudioEqualizer eq = mediaPlayer.getAudioEqualizer();
        eq.setEnabled(true);
        setupEqualizerBands(eq);

        mediaPlayer.setOnReady(() -> {
            Duration total = mediaPlayer.getMedia().getDuration();
            progressSlider.setMax(total.toSeconds());
            totalTimeLabel.setText(formatTime(total));
            if (coverArt.getImage() == null) coverArt.setImage(new Image("file:default_cover.png"));
        });

        mediaPlayer.currentTimeProperty().addListener((obs, oldT, newT) -> {
            if (!progressSlider.isValueChanging()) {
                progressSlider.setValue(newT.toSeconds());
                currentTimeLabel.setText(formatTime(newT));
            }
        });

        mediaPlayer.setOnEndOfMedia(() -> {
            if (isRepeat) playSongAtIndex(currentIndex);
            else next();
        });

        mediaPlayer.play();
        nowPlaying.setText("Now Playing: " + name);
        coverArt.setFitHeight(200);
        coverArt.setPreserveRatio(true);
    }

    private void setupEqualizerBands(AudioEqualizer eq) {
        eq.getBands().clear();
        double[] centers = {60, 170, 310, 600, 1000, 3000, 6000, 12000, 14000, 16000};
        double bandwidth = 1.0;
        equalizerSliders.clear();
        for (int i = 0; i < centers.length; i++) {
            EqualizerBand band = new EqualizerBand(centers[i], bandwidth, 0.0);
            eq.getBands().add(band);
            Slider s = new Slider(-24, 12, 0);
            s.setShowTickLabels(true);
            s.setShowTickMarks(true);
            final int idx = i;
            s.valueProperty().addListener((obs, oldV, newV) -> band.setGain(newV.doubleValue()));
            equalizerSliders.put(idx, s);
        }
    }

    private void seekMedia() {
        if (mediaPlayer != null) {
            mediaPlayer.seek(Duration.seconds(progressSlider.getValue()));
        }
    }

    private void deleteSong() {
        int idx = playlistView.getSelectionModel().getSelectedIndex();
        if (idx >= 0) {
            String removed = playlistView.getItems().get(idx);
            playlist.remove(removed);
            fullPlaylist.remove(removed);
            songPaths.remove(removed);
            playlistView.getItems().remove(idx);
            if (idx == currentIndex) {
                if (mediaPlayer != null) {
                    mediaPlayer.stop();
                    mediaPlayer = null;
                }
                nowPlaying.setText("NOW PLAYING:- ");
                coverArt.setImage(null);
            }
            if (idx < currentIndex) currentIndex--;
        }
    }

    private void openSettings() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Equalizer Settings");
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));
        double[] centers = {60, 170, 310, 600, 1000, 3000, 6000, 12000, 14000, 16000};
        for (int i = 0; i < centers.length; i++) {
            grid.add(new Label((int) centers[i] + " Hz"), 0, i);
            grid.add(equalizerSliders.get(i), 1, i);
        }
        dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
        dialog.getDialogPane().setContent(grid);
        dialog.showAndWait();
    }

    private void openShareDialog() {
        if (currentIndex < 0) return;
        String path = songPaths.get(playlist.get(currentIndex));
        ChoiceDialog<String> dialog = new ChoiceDialog<>("TELEGRAM", Arrays.asList("TELEGRAM", "TIKTOCK", "INSTAGRAM", "FACEBOOK", "BLUETOOTH"));
        dialog.setTitle("SHARE SONG");
        dialog.setHeaderText("CHOOSE PLATFORM TO SHARE");
        dialog.setContentText("SHARE VIA:-");
        dialog.showAndWait().ifPresent(p -> shareToPlatform(p, path));
    }

    private void shareToPlatform(String platform, String path) {
        switch (platform) {
            case "TELEGRAM":
                openLink("https://t.me/share/url?url=" + urlEncode(path) + "&text=" + urlEncode("Check out this song!"));
                break;
            case "FACEBOOK":
                openLink("https://www.facebook.com/sharer/sharer.php?u=" + urlEncode(path));
                break;
            default:
                copyToClipboard(path);
                showAlert("Link/path copied for " + platform);
        }
    }

    private void openLink(String uri) {
        if (Desktop.isDesktopSupported()) {
            try {
                Desktop.getDesktop().browse(URI.create(uri));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void copyToClipboard(String text) {
        ClipboardContent c = new ClipboardContent();
        c.putString(text);
        Clipboard.getSystemClipboard().setContent(c);
    }

    private void showAlert(String m) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Share");
        a.setHeaderText(null);
        a.setContentText(m);
        a.showAndWait();
    }

    private String urlEncode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private String formatTime(Duration d) {
        int mins = (int) d.toMinutes();
        int secs = (int) d.toSeconds() % 60;
        return String.format("%02d:%02d", mins, secs);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
