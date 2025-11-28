package com.examapp.controller;

import com.examapp.Main;
import com.examapp.data.QuestionManager;
import com.examapp.model.Question;
import com.examapp.model.Subject;
import com.examapp.util.IconHelper;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Callback;

import java.io.IOException;
import java.util.List;

/**
 * 错题分析控制器 - 按错误次数排序显示错题
 */
public class WrongAnalysisController {
    @FXML private Label titleLabel;
    @FXML private Button backButton;
    @FXML private ListView<Question> wrongQuestionsListView;
    
    private Subject subject;
    private QuestionManager questionManager;
    
    @FXML
    private void initialize() {
        questionManager = QuestionManager.getInstance();
        setupListView();
        setupIcons();
    }
    
    public void setSubject(Subject subject) {
        this.subject = subject;
        titleLabel.setText(subject.getDisplayName() + " - 错题分析");
        loadWrongQuestions();
    }
    
    private void setupIcons() {
        if (backButton != null) {
            backButton.setGraphic(IconHelper.getBackIcon(16));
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
    
    private void loadWrongQuestions() {
        List<Question> wrongQuestions = questionManager.getQuestionsSortedByWrongCount(subject.getId());
        wrongQuestionsListView.getItems().setAll(wrongQuestions);
        
        if (wrongQuestions.isEmpty()) {
            wrongQuestionsListView.setPlaceholder(new Label("恭喜！该题库暂无错题记录。"));
        }
    }
    
    private void setupListView() {
        wrongQuestionsListView.setCellFactory(new Callback<ListView<Question>, ListCell<Question>>() {
            @Override
            public ListCell<Question> call(ListView<Question> listView) {
                return new WrongQuestionCell();
            }
        });

        wrongQuestionsListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Question selected = wrongQuestionsListView.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    showQuestionDetails(selected);
                }
            }
        });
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
            showSimpleQuestionDetails(question);
        }
    }

    private void showSimpleQuestionDetails(Question question) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("题目详情");
        dialog.setHeaderText(String.format("[%s] 错误次数: %d", question.getType(), question.getWrongAnswerCount()));

        VBox dialogContent = new VBox(10);
        dialogContent.setPadding(new Insets(10));

        TextArea questionArea = new TextArea("题目: " + question.getQuestionText());
        questionArea.setWrapText(true);
        questionArea.setEditable(false);
        questionArea.setPrefHeight(100);

        StringBuilder optionsText = new StringBuilder("选项:\n");
        if (question.getOptions() != null && !question.getOptions().isEmpty()) {
            for (String option : question.getOptions()) {
                optionsText.append(option).append("\n");
            }
        } else {
            optionsText.append("无\n");
        }
        
        TextArea optionsArea = new TextArea(optionsText.toString());
        optionsArea.setWrapText(true);
        optionsArea.setEditable(false);
        optionsArea.setPrefHeight(120);

        TextFlow answerFlow = new TextFlow(
            new Text("正确答案: "),
            new Text(question.getFormattedAnswer()) {{ setStyle("-fx-font-weight: bold;"); }}
        );

        dialogContent.getChildren().addAll(questionArea, optionsArea, answerFlow);
        
        if(question.getExplanation() != null && !question.getExplanation().isEmpty()){
             TextArea explanationArea = new TextArea("解析:\n" + question.getExplanation());
             explanationArea.setWrapText(true);
             explanationArea.setEditable(false);
             explanationArea.setPrefHeight(150);
             dialogContent.getChildren().add(explanationArea);
        }

        dialog.getDialogPane().setContent(dialogContent);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    // 自定义 ListCell
    static class WrongQuestionCell extends ListCell<Question> {
        private VBox content = new VBox(10);
        private Label wrongCountLabel = new Label();
        private Label questionTextLabel = new Label();
        private Label typeLabel = new Label();
        private Label answerLabel = new Label();

        public WrongQuestionCell() {
            super();
            
            // 顶部：错误次数标签
            HBox topBox = new HBox(10);
            topBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            
            Label countPrefix = new Label("错误次数:");
            countPrefix.setStyle("-fx-font-size: 12px; -fx-text-fill: #666;");
            
            wrongCountLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #D32F2F;");
            
            topBox.getChildren().addAll(countPrefix, wrongCountLabel);

            // 中部：题型和答案
            HBox middleBox = new HBox(15);
            middleBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            
            typeLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: white; -fx-background-color: #666666; -fx-padding: 3 8; -fx-background-radius: 4;");
            answerLabel.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #4CAF50;");
            
            middleBox.getChildren().addAll(typeLabel, answerLabel);
            
            // 底部：题目文本
            questionTextLabel.setWrapText(true);
            questionTextLabel.setStyle("-fx-font-size: 14px;");
            questionTextLabel.setPrefWidth(Double.MAX_VALUE);
            questionTextLabel.setMaxWidth(Double.MAX_VALUE);
            
            content.getChildren().addAll(topBox, middleBox, questionTextLabel);
            content.setPadding(new Insets(15));
            content.setStyle("-fx-background-color: white; -fx-border-color: #e0e0e0; -fx-border-width: 0 0 1 0;");
            content.setPrefWidth(Double.MAX_VALUE);
        }

        @Override
        protected void updateItem(Question item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
            } else {
                wrongCountLabel.setText(String.format("%d 次", item.getWrongAnswerCount()));
                questionTextLabel.setText(item.getQuestionText());
                typeLabel.setText(item.getType());
                answerLabel.setText("答案: " + item.getFormattedAnswer());
                setGraphic(content);
            }
        }
    }
}