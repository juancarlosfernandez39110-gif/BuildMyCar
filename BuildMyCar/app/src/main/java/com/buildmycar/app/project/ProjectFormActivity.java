package com.buildmycar.app.project;

import androidx.lifecycle.ViewModelProvider;

import com.buildmycar.app.R;
import com.buildmycar.app.databinding.ActivityProjectFormBinding;
import com.buildmycar.app.ui.FormActivity;

import java.util.Map;

public class ProjectFormActivity extends FormActivity<Project> {

    private ActivityProjectFormBinding binding;

    @Override
    protected void createScreen() {
        binding = ActivityProjectFormBinding.inflate(getLayoutInflater());
        createForm(binding.getRoot(), binding.toolbar, binding.progress, binding.save, binding.error,
                Map.of("name", binding.nameLayout), new ViewModelProvider(this).get(ProjectFormViewModel.class),
                R.string.add_project, R.string.edit_project);
    }

    @Override
    protected void fill(Project project) {
        binding.name.setText(project.name());
    }

    @Override
    protected Project read() {
        return new Project(text(binding.name));
    }
}
