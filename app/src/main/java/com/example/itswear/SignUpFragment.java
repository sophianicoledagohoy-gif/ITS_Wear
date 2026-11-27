package com.example.itswear;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.Objects;

public class SignUpFragment extends Fragment {

    private EditText etFullName;
    private EditText etIdNumber;
    private AutoCompleteTextView actvYearLevel;
    private EditText etPassword;
    private EditText etConfirmPassword;

    public SignUpFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sign_up, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etFullName = view.findViewById(R.id.et_full_name);
        etIdNumber = view.findViewById(R.id.et_id_number);
        actvYearLevel = view.findViewById(R.id.actv_year_level);
        etPassword = view.findViewById(R.id.et_password);
        etConfirmPassword = view.findViewById(R.id.et_confirm_password);

        // Populate Year Level Dropdown
        String[] yearLevels = new String[]{"1st Year", "2nd Year", "3rd Year", "4th Year"};
        ArrayAdapter<String> yearAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, yearLevels);
        actvYearLevel.setAdapter(yearAdapter);

        // Back button
        view.findViewById(R.id.btn_back).setOnClickListener(v -> {
            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                getParentFragmentManager().popBackStack();
            } else if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToFragment(new SignInFragment(), false);
            }
        });

        // Create Account Button -> Opens Store Activity
        view.findViewById(R.id.btn_create_account).setOnClickListener(v -> {
            String fullName = etFullName.getText().toString().trim();
            String idNumber = etIdNumber.getText().toString().trim();
            String yearLevel = actvYearLevel.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();

            if (TextUtils.isEmpty(fullName)) {
                etFullName.setError("Please enter your full name");
                etFullName.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(idNumber)) {
                etIdNumber.setError("Please enter your ID number");
                etIdNumber.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(yearLevel)) {
                actvYearLevel.setError("Please select your year level");
                actvYearLevel.requestFocus();
                return;
            }

            if (TextUtils.isEmpty(password)) {
                etPassword.setError("Please enter a password");
                etPassword.requestFocus();
                return;
            }

            if (!Objects.equals(password, confirmPassword)) {
                etConfirmPassword.setError("Passwords do not match");
                etConfirmPassword.requestFocus();
                return;
            }

            Toast.makeText(getContext(), "Account created successfully!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(getActivity(), StoreActivity.class);
            intent.putExtra(StoreActivity.EXTRA_USER_NAME, fullName);
            intent.putExtra(StoreActivity.EXTRA_STUDENT_ID, idNumber);
            startActivity(intent);
            if (getActivity() != null) {
                getActivity().finish();
            }
        });

        // Nav to Sign In
        view.findViewById(R.id.tv_link_sign_in).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToFragment(new SignInFragment(), true);
            }
        });
    }
}
