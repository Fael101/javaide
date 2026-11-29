package com.duy.ide.javaide.ai;

import android.app.Dialog;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.design.widget.BottomSheetDialogFragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.duy.ide.R;

public class AiChatDialog extends BottomSheetDialogFragment {
    public static final String TAG = "AiChatDialog";
    private static final String ARG_CONTEXT = "project_context";

    private TextView mAnswer;
    private EditText mQuestion;
    private Button mSend;
    private String mProjectContext;

    public static AiChatDialog newInstance(String projectContext) {
        AiChatDialog dialog = new AiChatDialog();
        Bundle args = new Bundle();
        args.putString(ARG_CONTEXT, projectContext);
        dialog.setArguments(args);
        return dialog;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_ai_chat, container, false);
        mQuestion = (EditText) view.findViewById(R.id.ai_question);
        mSend = (Button) view.findViewById(R.id.ai_send);
        mAnswer = (TextView) view.findViewById(R.id.ai_answer);
        mProjectContext = getArguments().getString(ARG_CONTEXT, "");

        mSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String question = mQuestion.getText().toString().trim();
                if (question.length() == 0) return;
                mSend.setEnabled(false);
                mAnswer.setText("Thinking...");
                new ChatTask().execute(question);
            }
        });
        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private class ChatTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            try {
                return AiApiClient.chat(getActivity(), params[0], mProjectContext);
            } catch (Exception e) {
                return "Error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            mAnswer.setText(result);
            mSend.setEnabled(true);
        }
    }
}
