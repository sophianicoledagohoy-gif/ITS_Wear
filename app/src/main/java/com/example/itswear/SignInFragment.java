package com.example.itswear;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class SignInFragment extends Fragment {

    private EditText etIdNumber;
    private EditText etPassword;

    public SignInFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sign_in, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etIdNumber = view.findViewById(R.id.et_id_number);
        etPassword = view.findViewById(R.id.et_password);

        // Back button configuration
        View btnBack = view.findViewById(R.id.btn_back);
        if (btnBack != null) {
            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                btnBack.setVisibility(View.VISIBLE);
                btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());
            } else {
                btnBack.setVisibility(View.GONE);
            }
        }

        // Log In button -> Opens Store Activity
        view.findViewById(R.id.btn_log_in).setOnClickListener(v -> {
            String idNumber = etIdNumber.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(idNumber)) {
                etIdNumber.setError("Please enter your ID Number");
                etIdNumber.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(password)) {
                etPassword.setError("Please enter your Password");
                etPassword.requestFocus();
                return;
            }

            Toast.makeText(getContext(), "Logged in successfully!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(getActivity(), StoreActivity.class);
            intent.putExtra(StoreActivity.EXTRA_USER_NAME, "Student " + idNumber);
            intent.putExtra(StoreActivity.EXTRA_STUDENT_ID, idNumber);
            startActivity(intent);
            if (getActivity() != null) {
                getActivity().finish();
            }
        });

        // Enter as Guest button -> Opens Store Activity as Guest
        View btnGuest = view.findViewById(R.id.btn_enter_guest);
        if (btnGuest != null) {
            btnGuest.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), StoreActivity.class);
                intent.putExtra(StoreActivity.EXTRA_USER_NAME, "Guest Crusader");
                intent.putExtra(StoreActivity.EXTRA_STUDENT_ID, "Guest Session");
                startActivity(intent);
            });
        }

        // Nav to Sign Up
        view.findViewById(R.id.tv_link_sign_up).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToFragment(new SignUpFragment(), true);
            }
        });

        // Forgot password click listener
        view.findViewById(R.id.tv_forgot_password).setOnClickListener(v -> 
            Toast.makeText(getContext(), "Password reset instructions sent", Toast.LENGTH_SHORT).show()
        );
    }
}
