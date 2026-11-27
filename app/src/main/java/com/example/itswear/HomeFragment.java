package com.example.itswear;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {

    private static final String ARG_NAME = "arg_name";
    private static final String ARG_DETAIL = "arg_detail";

    private String userName = "Guest User";
    private String userDetail = "Guest Mode Access";

    public HomeFragment() {
        // Required empty public constructor
    }

    public static HomeFragment newInstance(String name, String detail) {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        args.putString(ARG_NAME, name);
        args.putString(ARG_DETAIL, detail);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            userName = getArguments().getString(ARG_NAME, "Guest User");
            userDetail = getArguments().getString(ARG_DETAIL, "Guest Mode Access");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView tvUserName = view.findViewById(R.id.tv_user_name);
        TextView tvUserDetail = view.findViewById(R.id.tv_user_detail);

        if (tvUserName != null) tvUserName.setText(userName);
        if (tvUserDetail != null) tvUserDetail.setText(userDetail);

        view.findViewById(R.id.btn_sign_out).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToFragment(new SignInFragment(), false);
            }
        });
    }
}
