package com.examapp.controller;

import com.examapp.Main;
import com.examapp.data.QuestionManager;
import com.examapp.model.Question;
import com.examapp.model.Subject;
import com.examapp.util.IconHelper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class WrongQuestionsController {

    @FXML private Label titleLabel;
    @FXML private Button backButton;
    @FXML private Button clearAllButton;
    @FXML private Label countLabel;
    @FXML private ListView<Question> wrongQuestionsListView;

    private Subject subject;
    private QuestionManager questionManager;

    @FXML
    private void initialize() {
        questionManager = QuestionManager.getInstance();
        setupIcons();
        setupListView();
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
        titleLabel.setText(subject.getDisplayName() + " - 错题本");
        loadWrongQuestions();
    }

    private void setupIcons() {
        if (backButton != null) {
            backButton.setGraphic(IconHelper.getBackIcon(16));
        }
    }

    private void setupListView() {
        wrongQuestionsListView.setCellFactory(lv -> new ListCell<Question>() {
            @Override
            protected void updateItem(Question question, boolean empty) {
                super.updateItem(question, empty);
                if (empty || question == null) {
                    setGraphic(null);
                } else {
                    setGraphic(createQuestionCell(question));
                }
            }
        });
    }

    private VBox createQuestionCell(Question question) {
        VBox cell = new VBox(10);
        cell.setPadding(new Insets(15));
        cell.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0;");
        cell.setPrefWidth(Double.MAX_VALUE);

        // 顶部：题型标签和题号
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        
        Label typeLabel = new Label("[" + question.getType() + "]");
        typeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: white; -fx-background-color: #666666; -fx-padding: 3 8; -fx-background-radius: 4;");
        
        Label idLabel = new Label("第 " + question.getRelativeId() + " 题");
        idLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #666; -fx-font-weight: bold;");
        
        headerBox.getChildren().addAll(typeLabel, idLabel);

        // 中间：题目文本
        Label questionLabel = new Label(question.getQuestionText());
        questionLabel.setWrapText(true);
        questionLabel.setStyle("-fx-font-size: 14px; -fx-padding: 5 0;");
        questionLabel.setPrefWidth(Double.MAX_VALUE);
        questionLabel.setMaxWidth(Double.MAX_VALUE);
        
        // 答案显示
        Label answerLabel = new Label("正确答案: " + question.getAnswer());
        answerLabel.setWrapText(true);
        answerLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #4CAF50; -fx-font-weight: bold; -fx-padding: 5 0;");

        // 底部：操作按钮
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_LEFT);
        
        Button viewButton = new Button("查看详情");
        viewButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
        viewButton.setOnAction(e -> showQuestionDetails(question));

        Button deleteButton = new Button("删除");
        deleteButton.setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        deleteButton.setOnAction(e -> deleteQuestion(question));

        buttonBox.getChildren().addAll(viewButton, deleteButton);

        cell.getChildren().addAll(headerBox, questionLabel, answerLabel, buttonBox);
        return cell;
    }

    private void loadWrongQuestions() {
        List<Question> wrongQuestions = questionManager.getWrongQuestions(subject.getId());
        wrongQuestionsListView.getItems().setAll(wrongQuestions);
        countLabel.setText("共 " + wrongQuestions.size() + " 道错题");
        clearAllButton.setDisable(wrongQuestions.isEmpty());
    }

    private void showQuestionDetails(Question question) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/question-details-dialog.fxml"));
            DialogPane dialogPane = loader.load();
            QuestionDetailsDialogController controller = loader.getController();
            controller.setQuestion(subject, question);

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("题目详情");

            dialog.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void deleteQuestion(Question question) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("确认删除");
        alert.setHeaderText("确定要从错题本中删除这道题吗?");
        alert.setContentText(question.getQuestionText().substring(0, Math.min(50, question.getQuestionText().length())) + "...");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            questionManager.updateQuestionStarStatus(question);
            question.setWrong(false);
            loadWrongQuestions();
        }
    }

    @FXML
    private void handleClearAll() {
        List<Question> wrongQuestions = questionManager.getWrongQuestions(subject.getId());
        if (wrongQuestions.isEmpty()) return;

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("确认清空");
        alert.setHeaderText("确定要清空所有错题吗?");
        alert.setContentText("此操作将删除 " + wrongQuestions.size() + " 道错题，无法恢复。");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            questionManager.clearAllWrongQuestions(subject.getId());
            loadWrongQuestions();
        }
    }

    @FXML
    private void handleBack() {
        try {
            if (subject != null) {
                Main.switchSceneWithData("/fxml/study-mode.fxml", subject.getDisplayName(), controller -> {
                    if (controller instanceof StudyModeController) {
                        ((StudyModeController) controller).setSubject(subject);
                    }
                });
            } else {
                Main.switchScene("/fxml/main.fxml", "");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}