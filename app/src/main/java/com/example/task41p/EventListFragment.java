package com.example.task41p;


import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.snackbar.Snackbar;

public class EventListFragment extends Fragment implements EventAdapter.EventClickListener {
    private EventViewModel eventViewModel;
    private EventAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_event_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new EventAdapter(this);
        recyclerView.setAdapter(adapter);

        eventViewModel = new ViewModelProvider(requireActivity()).get(EventViewModel.class);

        // Observe changes to the event list (LiveData auto-updates the UI)
        eventViewModel.getAllEvents().observe(getViewLifecycleOwner(), events -> {
            adapter.setEvents(events);
        });
    }

    @Override
    public void onEditClick(Event event) {
        // Pass the event ID to AddEventFragment so it can load the existing data
        Bundle bundle = new Bundle();
        bundle.putInt("eventId", event.getId());
        Navigation.findNavController(requireView())
                .navigate(R.id.action_eventListFragment_to_addEventFragment, bundle);
    }

    @Override
    public void onDeleteClick(Event event) {
        eventViewModel.delete(event);
        Snackbar.make(requireView(), "Event deleted", Snackbar.LENGTH_SHORT).show();
    }
}
