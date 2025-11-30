package org.example;

import com.squareup.okhttp.OkHttpClient;
import com.squareup.okhttp.Request;
import com.squareup.okhttp.Response;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class GPTClient {

    public static SurveyQuestion createQuestion(String topic) throws Exception {

        String prompt = "תייצר לי שאלה אחת קצרה בסקר בנושא: " + topic +
                " ו-4 תשובות קצרות. פורמט:\n" +
                "שאלה: ...\n" +
                "תשובה: ...\n" +
                "תשובה: ...\n" +
                "תשובה: ...\n" +
                "תשובה: ...";

        String encoded = URLEncoder.encode(prompt, StandardCharsets.UTF_8);

        String url = "http://app.seker.live/fm1/send-message?id=211789722&text=" + encoded;

        OkHttpClient client = new OkHttpClient();

        Response res = client.newCall(new Request.Builder().url(url).build()).execute();

        JSONObject json = new JSONObject(res.body().string());

        String extra = json.getString("extra");

        return SurveyQuestion.fromGPT(extra);
    }
}
